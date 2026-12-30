package dev.casteels.baropkamp.account;

/**
 * UC-051 step 2: the User Account whose Second Factor can be reset, as the confirmation names it.
 * @param platformHost A3: the User Account has the Platform Host role
 */
public record SecondFactorResetCandidate(long id, String name, String email, boolean platformHost) {
}
