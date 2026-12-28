package dev.casteels.baropkamp.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * UC-009 step 3: the name and email address of the person who gets a User Account.
 */
public record CreateUserAccount(
        // UC-009 A4: A missing name or one longer than 100 characters is refused.
        @NotBlank @Size(max = 100) String name,
        // UC-009 A2: A missing, invalid or too long email address is refused.
        @NotBlank @Email @Size(max = 254) String email) {
}
