package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * UC-046 Set Up Second Factor, and the reminder of UC-011 BR-009.
 */
@Service
@Transactional(readOnly = true)
public class SecondFactorService {

    private final SignInMethodRepository signInMethodRepository;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final SecondFactorSecrets secondFactorSecrets;
    private final Clock clock;

    public SecondFactorService(SignInMethodRepository signInMethodRepository,
            SecurityAuditLogRepository securityAuditLogRepository, SecondFactorSecrets secondFactorSecrets,
            Clock clock) {
        this.signInMethodRepository = signInMethodRepository;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.secondFactorSecrets = secondFactorSecrets;
        this.clock = clock;
    }

    /**
     * UC-011 BR-009: whether the dashboard shows the message that two-step verification is not enabled, and
     * UC-046's precondition: a password sign-in method without a Second Factor.
     */
    public boolean canSetUp(long userAccountId) {
        return signInMethodRepository.hasPasswordWithoutSecondFactor(userAccountId);
    }

    /**
     * UC-046 step 1: a new secret, which is only kept by the caller until the setup ends (BR-002).
     */
    public String newSecret() {
        return SecondFactor.newSecret();
    }

    /**
     * UC-046 step 4 and A1 without storing: UC-010 A2 keeps the secret aside until the Invitation is completed.
     * @throws WrongVerificationCodeException when the code does not belong to the secret at this moment
     */
    public void verify(String secret, String code) {
        // UC-046 BR-001: Only the code of the 30 seconds it is entered in, or just before or after, belongs.
        if (!SecondFactor.matches(secret, code, clock.instant())) {
            throw new WrongVerificationCodeException();
        }
    }

    /**
     * UC-046 steps 4–5: stores the secret when the code belongs to it; A1 when it does not.
     * @throws WrongVerificationCodeException when the code does not belong to the secret at this moment
     * @throws IllegalStateException when the User Account has no password sign-in method without Second Factor
     */
    @Transactional
    public void setUp(long userAccountId, String secret, String code) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        verify(secret, code);
        // UC-046 BR-002: The secret is stored only encrypted (C-024).
        if (!signInMethodRepository.setSecondFactor(userAccountId, secondFactorSecrets.encrypt(secret))) {
            throw new IllegalStateException("User Account " + userAccountId + " cannot set up a Second Factor");
        }
        securityAuditLogRepository.insert(SecurityAuditLogEntry.of(SecurityAuditEventType.SECOND_FACTOR_SET_UP, userAccountId, userAccountId, null, null, now));
    }
}
