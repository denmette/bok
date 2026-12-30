package dev.casteels.baropkamp.account;

import java.util.List;

/**
 * UC-048 step 2: the User Account of the signed-in Staff User with its sign-in methods.
 * @param signInMethods the number of sign-in methods of the User Account, of every kind
 * @param unusedRecoveryCodes the number of Recovery Codes of the Second Factor not used yet
 * @param onlyActivePlatformHost whether the User Account is the only active Platform Host
 */
public record OwnUserAccount(String name, String email, boolean platformHost, boolean hasPassword,
        boolean hasSecondFactor, List<AccountPasskey> passkeys, int signInMethods, int unusedRecoveryCodes,
        boolean onlyActivePlatformHost) {

    // UC-048 step 2: the only active Platform Host without a Passkey is advised to add one (OQ-233).
    public boolean lonePlatformHostAdvice() {
        return onlyActivePlatformHost && passkeys.isEmpty();
    }

    // UC-048 BR-001: The Second Factor of a Platform Host can be replaced but not removed.
    public boolean secondFactorRemovable() {
        return hasSecondFactor && !platformHost;
    }

    // UC-048 BR-001: A Passkey can be removed while the User Account keeps another sign-in method.
    public boolean passkeyRemovable() {
        return signInMethods > 1;
    }
}
