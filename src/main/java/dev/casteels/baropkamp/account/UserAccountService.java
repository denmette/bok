package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.mail.MailException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.validation.annotation.Validated;

/**
 * User Accounts of Staff Users.
 */
@Service
@Validated
@Transactional(readOnly = true)
public class UserAccountService {

    private static final Logger LOG = LoggerFactory.getLogger(UserAccountService.class);

    private static final Duration INVITATION_VALIDITY = Duration.ofDays(14);

    private final UserAccountRepository userAccountRepository;
    private final InvitationRepository invitationRepository;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final InvitationMailer invitationMailer;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public UserAccountService(UserAccountRepository userAccountRepository,
            InvitationRepository invitationRepository, SecurityAuditLogRepository securityAuditLogRepository,
            InvitationMailer invitationMailer, TransactionTemplate transactionTemplate, Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.invitationRepository = invitationRepository;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.invitationMailer = invitationMailer;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /**
     * Finds the User Account with an email address, ignoring upper and lower case.
     */
    public Optional<UserAccountSummary> findByEmail(String email) {
        return userAccountRepository.findByEmail(email.strip());
    }

    /**
     * UC-009 steps 3–7: creates an invited User Account and sends its Invitation; A1 when the email address is
     * used, A2 and A4 for invalid input, A3 when the Email Service does not accept the Invitation.
     * @param platformHostId the User Account of the Platform Host who creates it
     * @throws EmailAddressAlreadyUsedException A1, with the existing User Account
     */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public CreatedUserAccount create(@Valid CreateUserAccount command, long platformHostId) {
        String name = command.name().strip();
        String email = command.email().strip();
        InvitationToken token = InvitationToken.generate();
        OffsetDateTime now = OffsetDateTime.now(clock);
        UserAccountSummary created = transactionTemplate
                .execute(status -> insertInvited(name, email, platformHostId, now));
        return new CreatedUserAccount(created, sendInvitation(created, token));
    }

    private UserAccountSummary insertInvited(String name, String email, long platformHostId,
            OffsetDateTime now) {
        // UC-009 BR-001: No second User Account for an email address, ignoring case.
        userAccountRepository.findByEmail(email).ifPresent(existing -> {
            throw new EmailAddressAlreadyUsedException(existing);
        });
        long id;
        try {
            id = userAccountRepository.insertInvited(name, email, now);
        }
        catch (DuplicateKeyException ex) {
            // a concurrent creation of the same address passed the check above
            if (String.valueOf(ex.getMostSpecificCause().getMessage()).contains("user_account_email_uk")) {
                throw new EmailAddressAlreadyUsedException(userAccountRepository.findByEmail(email).orElseThrow());
            }
            throw ex;
        }
        securityAuditLogRepository.insert(new SecurityAuditLogEntry(SecurityAuditEventType.ACCOUNT_CREATED, id,
                platformHostId, null, null, null, null, now));
        return new UserAccountSummary(id, name, email, UserAccountStatus.INVITED);
    }

    private boolean sendInvitation(UserAccountSummary userAccount, InvitationToken token) {
        // UC-009 BR-004: One hand-over moment, in whole seconds, sets the expiry in email and record.
        OffsetDateTime handoverAt = OffsetDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        OffsetDateTime expiresAt = handoverAt.plus(INVITATION_VALIDITY);
        try {
            invitationMailer.sendInvitation(userAccount.name(), userAccount.email(), token.token(), expiresAt);
        }
        catch (MailException ex) {
            // UC-009 A3: the User Account stays invited; the Platform Host can resend later (UC-043)
            LOG.warn("Invitation email for User Account {} was not sent", userAccount.id(), ex);
            return false;
        }
        // UC-009 BR-004: The Invitation is recorded only after the Email Service accepted it.
        invitationRepository.insert(userAccount.id(), token.hash(), handoverAt, expiresAt);
        return true;
    }
}
