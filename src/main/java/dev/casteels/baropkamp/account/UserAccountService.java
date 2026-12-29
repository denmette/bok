package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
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

    private final UserAccountRepository userAccountRepository;
    private final Invitations invitations;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final InvitationMailer invitationMailer;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public UserAccountService(UserAccountRepository userAccountRepository,
            Invitations invitations, SecurityAuditLogRepository securityAuditLogRepository,
            InvitationMailer invitationMailer, TransactionTemplate transactionTemplate, Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.invitations = invitations;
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
        OffsetDateTime now = OffsetDateTime.now(clock);
        UserAccountSummary created = transactionTemplate
                .execute(status -> insertInvited(name, email, platformHostId, now));
        boolean sent = invitations.hand(created, (token, expiresAt) ->
                invitationMailer.sendInvitation(created.name(), created.email(), token, expiresAt));
        return new CreatedUserAccount(created, sent);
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
        securityAuditLogRepository.insert(SecurityAuditLogEntry.of(SecurityAuditEventType.ACCOUNT_CREATED, id, platformHostId, null, null, now));
        return new UserAccountSummary(id, name, email, UserAccountStatus.INVITED);
    }
}
