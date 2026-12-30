package dev.casteels.baropkamp.account;

/**
 * A Passkey sign-in method with the User Account it belongs to (UC-011 steps 3-4).
 */
record PasskeySignInMethod(long userAccountId, String name, String email, UserAccountStatus status, boolean enabled) {
}
