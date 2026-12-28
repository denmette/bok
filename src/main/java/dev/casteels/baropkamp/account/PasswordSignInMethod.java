package dev.casteels.baropkamp.account;

/**
 * The password sign-in method of a User Account: the Argon2id hash and the encrypted secret of the Second
 * Factor (C-024), null when it has none.
 */
public record PasswordSignInMethod(long userAccountId, String name, String email, UserAccountStatus status,
        String passwordHash, String encryptedSecondFactor) {

    boolean hasSecondFactor() {
        return encryptedSecondFactor != null;
    }
}
