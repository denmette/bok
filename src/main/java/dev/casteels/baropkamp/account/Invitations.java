package dev.casteels.baropkamp.account;

import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Hands an Invitation to a User Account by email and records it once the Email Service accepted it (UC-009
 * BR-004). The email itself differs per use case: UC-009 creates the account, UC-004 names the Activity.
 */
@Component
public class Invitations {

    private static final Logger LOG = LoggerFactory.getLogger(Invitations.class);
    private static final Duration VALIDITY = Duration.ofDays(14);

    /** The email that carries the Invitation link and its expiry; throws MailException when it is refused. */
    @FunctionalInterface
    public interface InvitationEmail {
        void send(String token, OffsetDateTime expiresAt);
    }

    private final InvitationRepository invitationRepository;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public Invitations(InvitationRepository invitationRepository, TransactionTemplate transactionTemplate,
            Clock clock) {
        this.invitationRepository = invitationRepository;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /** Sends the Invitation; true when the Email Service accepted it. Runs outside any transaction. */
    public boolean hand(UserAccountSummary account, InvitationEmail email) {
        InvitationToken token = InvitationToken.generate();
        // UC-009 BR-004: One hand-over moment, in whole seconds, sets the expiry in email and record.
        OffsetDateTime handoverAt = OffsetDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        OffsetDateTime expiresAt = handoverAt.plus(VALIDITY);
        try {
            email.send(token.token(), expiresAt);
        }
        catch (MailException ex) {
            // UC-009 A3: the User Account stays invited; the Platform Host can resend later (UC-043)
            // UC-004 A9: The Pending Assignment stays, the earlier Invitation links too.
            LOG.warn("Invitation email for User Account {} was not sent", account.id(), ex);
            return false;
        }
        // UC-009 BR-004: The Invitation is recorded only after the Email Service accepted it.
        transactionTemplate.executeWithoutResult(status -> {
            // UC-004 A2, A7: the new single-use Invitation makes every earlier link invalid at once (UC-043 BR-002)
            invitationRepository.invalidateValid(account.id(), handoverAt);
            invitationRepository.insert(account.id(), token.hash(), handoverAt, expiresAt);
        });
        return true;
    }
}
