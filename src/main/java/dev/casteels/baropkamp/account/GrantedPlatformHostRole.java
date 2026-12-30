package dev.casteels.baropkamp.account;

/**
 * UC-049 step 5: the Platform Host role was granted.
 * @param emailSent false for A5, when the Email Service did not accept the email of BR-003
 */
public record GrantedPlatformHostRole(String name, boolean emailSent) {
}
