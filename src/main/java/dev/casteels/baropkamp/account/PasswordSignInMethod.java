package dev.casteels.baropkamp.account;

/**
 * The password sign-in method of a User Account: the Argon2id hash and the secret of the second factor.
 */
public record PasswordSignInMethod(long userAccountId, String name, String email, UserAccountStatus status,
        String passwordHash, String secondFactorSecret) {
}
