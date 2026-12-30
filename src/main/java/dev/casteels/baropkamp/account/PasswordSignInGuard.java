package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * The block of password sign-in per email address (UC-011 BR-002, A7): every wrong password or code, at the
 * sign-in and on "Mijn account" (UC-048 A1, A11), counts here and is recorded as a Failed Sign-in. The methods
 * run in the transaction of the caller; the report of a block is made after the attempt was answered (BR-005).
 */
@Component
class PasswordSignInGuard {

    private static final Duration FAILURE_WINDOW = Duration.ofMinutes(15);
    private static final Duration BLOCK = Duration.ofMinutes(15);
    private static final int FAILURES_BEFORE_BLOCK = 4;

    /**
     * A failed password check.
     * @param blocked whether this failure started the block (A7)
     * @param reportFor the name of the User Account whose block to report, or null when there is none to report
     */
    record Failure(boolean blocked, String reportFor) {
    }

    private final PasswordSignInGuardRepository guardRepository;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final BlockReporter blockReporter;

    PasswordSignInGuard(PasswordSignInGuardRepository guardRepository,
            SecurityAuditLogRepository securityAuditLogRepository, BlockReporter blockReporter) {
        this.guardRepository = guardRepository;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.blockReporter = blockReporter;
    }

    /**
     * Locks the address until the transaction ends and tells whether password sign-in for it is blocked; an
     * attempt during a block is recorded as a Failed Sign-in.
     * @param address the email address in lower case
     */
    boolean blocked(Optional<UserAccountSummary> owner, String address, OffsetDateTime now) {
        guardRepository.lock(address);
        guardRepository.removePassed(address, now.minus(FAILURE_WINDOW), now);
        // UC-011 A7: During a block no password is checked, and the attempt does not count.
        if (guardRepository.isBlocked(address, now)) {
            auditFailedSignIn(owner, address, now);
            return true;
        }
        return false;
    }

    // UC-011 BR-002: A wrong password and a wrong code count alike toward the block of the address.
    Failure fail(Optional<UserAccountSummary> owner, String address, OffsetDateTime now) {
        auditFailedSignIn(owner, address, now);
        // UC-011 BR-002: The fifth failure while four earlier ones are under 15 minutes old blocks for 15 minutes.
        if (guardRepository.countFailures(address) >= FAILURES_BEFORE_BLOCK) {
            guardRepository.removeFailures(address);
            guardRepository.insertBlock(address, now.plus(BLOCK));
            return new Failure(true, owner.map(UserAccountSummary::name).orElse(null));
        }
        guardRepository.insertFailure(address, now);
        return new Failure(false, null);
    }

    /** Reports the block a failure started, outside the transaction of the attempt. */
    void report(Failure failure, OffsetDateTime now) {
        if (failure.reportFor() != null) {
            // UC-011 BR-002: A block is reported only when the address belongs to a User Account.
            blockReporter.report(failure.reportFor(), now.truncatedTo(ChronoUnit.SECONDS));
        }
    }

    void auditFailedSignIn(Optional<UserAccountSummary> owner, String address, OffsetDateTime now) {
        securityAuditLogRepository.insert(new SecurityAuditLogEntry(SecurityAuditEventType.FAILED_SIGN_IN,
                owner.map(UserAccountSummary::id).orElse(null), null, null, address, null, null, now));
    }
}
