package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.account.AccountChangeMailer.Change;
import dev.casteels.baropkamp.account.EmailChangeOutcome.Reason;
import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.validation.annotation.Validated;

/**
 * UC-048 A10, A12 and A16: the own email address, changed once the confirmation link to the new address is opened
 * while signed in with the same User Account (BR-005).
 */
@Service
@Validated
@Transactional(readOnly = true)
public class EmailChangeService {

    private static final Logger LOG = LoggerFactory.getLogger(EmailChangeService.class);
    private static final Duration VALIDITY = Duration.ofHours(24);

    private final UserAccountRepository userAccountRepository;
    private final EmailChangeRequestRepository emailChangeRequestRepository;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final AccountChangeMailer mailer;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public EmailChangeService(UserAccountRepository userAccountRepository,
            EmailChangeRequestRepository emailChangeRequestRepository,
            SecurityAuditLogRepository securityAuditLogRepository, AccountChangeMailer mailer,
            TransactionTemplate transactionTemplate, Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.emailChangeRequestRepository = emailChangeRequestRepository;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.mailer = mailer;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /**
     * UC-048 A10 steps 1–3: sends the confirmation link to the new address and keeps it once the Email Service
     * accepted it, with the device it was requested from (BR-003); nothing changes yet.
     * @param userAgent what the browser reports about itself, for the change notification (BR-003)
     * @return false for A16, when the Email Service does not accept the email; nothing is kept then
     * @throws EmailAddressAlreadyUsedException A10 step 2, when another User Account uses the address
     * @throws RecentConfirmationRequiredException A11
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public boolean requestChange(SignedInStaffUser staffUser, RecentConfirmation confirmation,
            // UC-009 A2: A missing, invalid or too long email address is refused.
            @NotBlank @Email @Size(max = 254) String newEmail, String userAgent) {
        long id = staffUser.userAccountId();
        OffsetDateTime now = OffsetDateTime.now(clock);
        RecentConfirmation.require(staffUser, confirmation, now);
        String email = newEmail.strip();
        // UC-009 BR-001: No address another User Account uses, ignoring case.
        Optional<UserAccountSummary> other = otherUserAccount(email, id);
        if (other.isPresent()) {
            throw new EmailAddressAlreadyUsedException(other.get());
        }
        InvitationToken token = InvitationToken.generate();
        // UC-048 BR-005: valid only before the moment exactly 24 hours after its email was handed over
        OffsetDateTime requestedAt = now.truncatedTo(ChronoUnit.SECONDS);
        OffsetDateTime expiresAt = requestedAt.plus(VALIDITY);
        String name = userAccountRepository.findById(id).orElseThrow().name();
        try {
            mailer.sendEmailConfirmation(name, email, token.token(), expiresAt);
        }
        catch (MailException ex) {
            // UC-048 A16: the email address stays, and no confirmation link is kept
            LOG.warn("Email change confirmation for User Account {} was not sent", id, ex);
            return false;
        }
        // UC-048 BR-003: the notification names the device the change was requested from, not the one opening
        String device = mailer.deviceDescription(userAgent);
        // UC-048 BR-005: kept only once the Email Service accepted its email, in place of an earlier one
        transactionTemplate.executeWithoutResult(status ->
                emailChangeRequestRepository.replace(id, email, token.hash(), requestedAt, expiresAt, device));
        return true;
    }

    /**
     * UC-048 A10 step 4: checks the link, changes the email address, records Email Changed and sends the change
     * notification to the previous address; A12 when the link is not valid.
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public EmailChangeOutcome confirm(SignedInStaffUser staffUser, String token) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        String previousEmail = userAccountRepository.findById(staffUser.userAccountId()).orElseThrow().email();
        String[] requestedFrom = new String[1];
        EmailChangeOutcome outcome;
        try {
            outcome = transactionTemplate.execute(status -> change(staffUser, token, now, requestedFrom));
        }
        catch (DuplicateKeyException ex) {
            // a concurrent change took the address after the check of UC-009 BR-001
            if (String.valueOf(ex.getMostSpecificCause().getMessage()).contains("user_account_email_uk")) {
                return new EmailChangeOutcome.Refused(Reason.ADDRESS_TAKEN);
            }
            throw ex;
        }
        if (outcome instanceof EmailChangeOutcome.Changed changed) {
            // UC-048 BR-003: to the previous address, naming the device that requested the change in A10
            mailer.sendChangeNotification(changed.staffUser().name(), previousEmail, Change.EMAIL_CHANGED,
                    changed.staffUser().email(), now, requestedFrom[0]);
        }
        // UC-048 A12: a refused link records no event and sends no change notification
        return outcome;
    }

    // UC-048 BR-005: single-use, before its expiry, the latest request, of the same User Account, the address free
    private EmailChangeOutcome change(SignedInStaffUser staffUser, String token, OffsetDateTime now,
            String[] requestedFrom) {
        long id = staffUser.userAccountId();
        Optional<EmailChangeRequest> found = emailChangeRequestRepository.lockByTokenHash(InvitationToken.hash(token));
        if (found.isEmpty()) {
            return new EmailChangeOutcome.Refused(Reason.REPLACED);
        }
        EmailChangeRequest request = found.get();
        // UC-048 BR-005: Only the same User Account can confirm the change.
        if (request.userAccountId() != id) {
            return new EmailChangeOutcome.Refused(Reason.OTHER_USER_ACCOUNT);
        }
        if (request.usedAt() != null) {
            return new EmailChangeOutcome.Refused(Reason.USED);
        }
        // UC-048 BR-005: At the expiry moment and later the link is refused.
        if (!now.isBefore(request.expiresAt())) {
            return new EmailChangeOutcome.Refused(Reason.EXPIRED);
        }
        // UC-048 BR-005: UC-009 BR-001 is checked again when the link is opened.
        if (otherUserAccount(request.newEmail(), id).isPresent()) {
            return new EmailChangeOutcome.Refused(Reason.ADDRESS_TAKEN);
        }
        requestedFrom[0] = request.deviceDescription();
        userAccountRepository.updateEmail(id, request.newEmail());
        emailChangeRequestRepository.markUsed(request.id(), now);
        securityAuditLogRepository.insert(SecurityAuditLogEntry.of(SecurityAuditEventType.EMAIL_CHANGED, id, id,
                null, null, now));
        String name = userAccountRepository.findById(id).orElseThrow().name();
        return new EmailChangeOutcome.Changed(staffUser.renamed(name, request.newEmail()));
    }

    private Optional<UserAccountSummary> otherUserAccount(String email, long id) {
        return userAccountRepository.findByEmail(email).filter(account -> account.id() != id);
    }
}
