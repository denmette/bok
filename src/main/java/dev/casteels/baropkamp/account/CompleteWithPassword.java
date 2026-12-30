package dev.casteels.baropkamp.account;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * UC-010 A2: the password and the Second Factor kept aside, and the browser the Invitation is completed in.
 * @param secondFactorSecret the secret of the Second Factor that was set up, or null after "Later" (A2 step 3)
 * @param deviceIdentifier the identifier the browser holds (UC-011 BR-006), or null when it holds none
 * @param userAgent what the browser reports about itself
 */
public record CompleteWithPassword(
        @NotNull String token,
        // UC-048 BR-004: A new password has at least 12 characters.
        @NotNull @Size(min = 12) String password,
        String secondFactorSecret,
        String deviceIdentifier,
        String userAgent) {

    @Override
    public String toString() {
        return "CompleteWithPassword[password and secret hidden]";
    }
}
