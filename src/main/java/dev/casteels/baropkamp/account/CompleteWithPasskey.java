package dev.casteels.baropkamp.account;

import jakarta.validation.constraints.NotNull;

/**
 * UC-010 steps 3-4: the Passkey kept aside, and the browser the Invitation is completed in.
 * @param registration the options the device registered the Passkey with
 * @param credentialJson what the device answered, as the browser gives it
 * @param deviceIdentifier the identifier the browser holds (UC-011 BR-006), or null when it holds none
 * @param userAgent what the browser reports about itself
 */
public record CompleteWithPasskey(
        @NotNull String token,
        @NotNull PasskeyRegistration registration,
        @NotNull String credentialJson,
        String deviceIdentifier,
        String userAgent) {
}
