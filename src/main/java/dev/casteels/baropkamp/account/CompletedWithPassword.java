package dev.casteels.baropkamp.account;

import java.util.List;

/**
 * UC-010 steps 5 to 8 with a password.
 * @param recoveryCodes the Recovery Codes of the Second Factor, to show once in step 8; empty without one
 */
public record CompletedWithPassword(SignInOutcome.SignedIn signedIn, List<String> recoveryCodes) {
}
