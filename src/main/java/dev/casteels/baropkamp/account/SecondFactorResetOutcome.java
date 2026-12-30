package dev.casteels.baropkamp.account;

/**
 * UC-051 step 5: the Second Factor was reset.
 * @param emailSent false for A5, when the Email Service did not accept the email of BR-004
 */
public record SecondFactorResetOutcome(String name, boolean emailSent) {
}
