package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.notification.NotificationRepository;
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
 * UC-004 step 6: the emails of an appointment, sent after it is stored. A refused email keeps the appointment
 * (OQ-183); an Invitation is recorded only once its email was accepted.
 */
@Component
public class PrimarySupervisorEmails {

    private static final Logger LOG = LoggerFactory.getLogger(PrimarySupervisorEmails.class);
    private static final Duration INVITATION_VALIDITY = Duration.ofDays(14);

    private final InvitationMailer mailer;
    private final InvitationRepository invitationRepository;
    private final NotificationRepository notificationRepository;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public PrimarySupervisorEmails(InvitationMailer mailer, InvitationRepository invitationRepository,
            NotificationRepository notificationRepository, TransactionTemplate transactionTemplate, Clock clock) {
        this.mailer = mailer;
        this.invitationRepository = invitationRepository;
        this.notificationRepository = notificationRepository;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /** UC-004 step 6: the email to an appointed active User Account; true when the Email Service accepted it. */
    public boolean sendAppointed(long notificationId, UserAccountSummary account, String activityName) {
        try {
            mailer.sendAppointed(account.name(), account.email(), activityName);
        }
        catch (MailException ex) {
            // OQ-183: the appointment stays; the Platform Host sees that the email was not sent
            LOG.warn("Appointment email for User Account {} was not sent", account.id(), ex);
            return false;
        }
        transactionTemplate.executeWithoutResult(status ->
                notificationRepository.markEmailSent(notificationId, OffsetDateTime.now(clock)));
        return true;
    }

    /** UC-004 A1, A2, A7: the Invitation for the Primary Supervisor role; true when the Email Service accepted it. */
    public boolean sendInvitation(UserAccountSummary account, String activityName) {
        InvitationToken token = InvitationToken.generate();
        // UC-009 BR-004: One hand-over moment, in whole seconds, sets the expiry in email and record.
        OffsetDateTime handoverAt = OffsetDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        OffsetDateTime expiresAt = handoverAt.plus(INVITATION_VALIDITY);
        try {
            mailer.sendPrimarySupervisorInvitation(account.name(), account.email(), token.token(), expiresAt,
                    activityName);
        }
        catch (MailException ex) {
            // OQ-183: the Pending Assignment stays, the earlier Invitation links too; the Platform Host can resend
            LOG.warn("Invitation email for User Account {} was not sent", account.id(), ex);
            return false;
        }
        transactionTemplate.executeWithoutResult(status -> {
            // UC-004 A2, A7: the new single-use Invitation makes every earlier link invalid at once (UC-043 BR-002)
            invitationRepository.invalidateValid(account.id(), handoverAt);
            invitationRepository.insert(account.id(), token.hash(), handoverAt, expiresAt);
        });
        return true;
    }
}
