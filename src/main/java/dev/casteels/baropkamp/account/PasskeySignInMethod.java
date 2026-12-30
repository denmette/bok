package dev.casteels.baropkamp.account;

/**
 * A Passkey sign-in method with the User Account it belongs to (UC-011 A1).
 */
record PasskeySignInMethod(long userAccountId, String name, String email, UserAccountStatus status, boolean enabled) {
}
