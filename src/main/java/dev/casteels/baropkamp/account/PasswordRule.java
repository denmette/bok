package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.account.NewPasswordRefusedException.Reason;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * UC-048 BR-004 Password Rule, shared by UC-048 A2, A14 and UC-010 A2 step 1.
 */
@Component
public class PasswordRule {

    private static final Logger LOG = LoggerFactory.getLogger(PasswordRule.class);
    private static final int MIN_LENGTH = 12;

    private final LeakedPasswordServiceClient leakedPasswordService;
    private final PasswordEncoder passwordEncoder;

    PasswordRule(LeakedPasswordServiceClient leakedPasswordService, PasswordEncoder passwordEncoder) {
        this.leakedPasswordService = leakedPasswordService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Checks a new password; call it outside a transaction, as it may wait for the Leaked Password Service.
     * @param currentHash the hash of the current password, or null when the User Account has none
     * @throws NewPasswordRefusedException with the reason the new password is marked with
     */
    public void check(String password, String currentHash) {
        // UC-048 BR-004: A new password has at least 12 characters.
        if (password == null || password.length() < MIN_LENGTH) {
            throw new NewPasswordRefusedException(Reason.TOO_SHORT);
        }
        // UC-048 BR-004: A new password differs from the current password.
        if (currentHash != null && passwordEncoder.matches(password, currentHash)) {
            throw new NewPasswordRefusedException(Reason.SAME_AS_CURRENT);
        }
        // UC-048 BR-004: A new password is not known from a data leak (NFR-026).
        if (knownFromDataLeak(password)) {
            throw new NewPasswordRefusedException(Reason.LEAKED);
        }
    }

    private boolean knownFromDataLeak(String password) {
        try {
            return leakedPasswordService.knownFromDataLeak(password);
        }
        catch (LeakedPasswordServiceUnavailableException ex) {
            // NFR-026: skipped and logged, without the password or its hash
            LOG.warn("Leaked password check skipped: the Leaked Password Service gave no answer within 2 seconds");
            return false;
        }
    }
}
