package dev.casteels.baropkamp.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * UC-011 A2 step 1: what the Staff User enters, and the browser it comes from.
 * @param deviceIdentifier the identifier the browser holds (BR-006), or null when it holds none
 * @param userAgent what the browser reports about itself (BR-007)
 */
public record PasswordSignIn(
        // UC-011 A11: A missing, invalid or too long email address is refused.
        @NotBlank @Email @Pattern(regexp = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+") @Size(max = 254) String email,
        String password,
        String secondFactor,
        String deviceIdentifier,
        String userAgent) {
}
