package dev.casteels.baropkamp.account;

/**
 * UC-049 step 2: the User Account that can receive the Platform Host role, as the confirmation names it.
 * @param invited A1: the role takes effect only when the Invitation is completed
 */
public record PlatformHostCandidate(long id, String name, String email, boolean invited) {
}
