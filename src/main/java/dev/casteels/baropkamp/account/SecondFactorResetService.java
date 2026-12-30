package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * UC-051 Reset Second Factor.
 */
@Service
@Transactional(readOnly = true)
public class SecondFactorResetService {

    private static final Logger LOG = LoggerFactory.getLogger(SecondFactorResetService.class);

    private final UserAccountRepository userAccountRepository;
    private final SignInMethodRepository signInMethodRepository;
    private final RecoveryCodes recoveryCodes;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final SecondFactorResetMailer mailer;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public SecondFactorResetService(UserAccountRepository userAccountRepository,
            SignInMethodRepository signInMethodRepository, RecoveryCodes recoveryCodes,
            SecurityAuditLogRepository securityAuditLogRepository, SecondFactorResetMailer mailer,
            TransactionTemplate transactionTemplate, Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.signInMethodRepository = signInMethodRepository;
        this.recoveryCodes = recoveryCodes;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.mailer = mailer;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /** UC-051 step 1: the User Accounts whose name or email address contains the search term. */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    public List<UserAccountSummary> search(String term, int offset, int limit) {
        return userAccountRepository.search(term, offset, limit);
    }

    @PreAuthorize("hasRole('PLATFORM_HOST')")
    public int count(String term) {
        return userAccountRepository.count(term);
    }

    /**
     * UC-051 step 2: the User Account to confirm the reset for; A3 when it has the Platform Host role.
     * @throws OwnSecondFactorException A1
     * @throws NoSecondFactorException A2
     */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    public SecondFactorResetCandidate check(long userAccountId, long platformHostId) {
        return candidate(userAccountId, platformHostId);
    }

    /**
     * UC-051 steps 3–5: removes the Second Factor and voids its Recovery Codes, records Second Factor Reset with
     * the Platform Host who confirmed the check of the identity, and hands the email to the Email Service; A5
     * when it does not accept it.
     * @throws OwnSecondFactorException A1
     * @throws NoSecondFactorException A2, also when the Second Factor was removed since step 2
     */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public SecondFactorResetOutcome reset(long userAccountId, long platformHostId) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        SecondFactorResetCandidate reset = transactionTemplate.execute(status -> {
            SecondFactorResetCandidate candidate = candidate(userAccountId, platformHostId);
            // UC-051 BR-003: The reset removes the Second Factor and voids all its Recovery Codes, nothing else.
            recoveryCodes.voidAll(userAccountId);
            if (!signInMethodRepository.removeSecondFactor(userAccountId)) {
                throw new NoSecondFactorException(candidate.name());
            }
            // UC-051 BR-002: the event names the Platform Host who confirmed the check of the identity
            securityAuditLogRepository.insert(SecurityAuditLogEntry.of(SecurityAuditEventType.SECOND_FACTOR_RESET,
                    userAccountId, platformHostId, null, null, now));
            return candidate;
        });
        String resetBy = userAccountRepository.findById(platformHostId).orElseThrow().name();
        try {
            mailer.sendReset(reset.name(), reset.email(), resetBy, now.truncatedTo(ChronoUnit.SECONDS),
                    reset.platformHost());
        }
        catch (MailException ex) {
            // UC-051 A5: The Second Factor stays reset and the event recorded.
            LOG.warn("Second Factor reset email for User Account {} was not sent", userAccountId, ex);
            return new SecondFactorResetOutcome(reset.name(), false);
        }
        return new SecondFactorResetOutcome(reset.name(), true);
    }

    private SecondFactorResetCandidate candidate(long userAccountId, long platformHostId) {
        // UC-051 BR-001: A Platform Host never resets the Second Factor of their own User Account.
        if (userAccountId == platformHostId) {
            throw new OwnSecondFactorException();
        }
        UserAccountSummary account = userAccountRepository.findById(userAccountId).orElseThrow();
        // UC-051 A2: only a password sign-in method with a Second Factor can be reset
        if (!signInMethodRepository.hasSecondFactor(userAccountId)) {
            throw new NoSecondFactorException(account.name());
        }
        return new SecondFactorResetCandidate(account.id(), account.name(), account.email(),
                userAccountRepository.isPlatformHost(userAccountId));
    }
}
