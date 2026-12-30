package dev.casteels.baropkamp.account;

import java.util.List;

/**
 * UC-048 step 2: the User Account of the signed-in Staff User with its sign-in methods.
 * @param signInMethods the number of sign-in methods of the User Account, of every kind
 */
public record OwnUserAccount(String name, String email, boolean platformHost, boolean hasPassword,
        boolean hasSecondFactor, List<AccountPasskey> passkeys, int signInMethods) {

    // UC-048 BR-001: The Second Factor of a Platform Host can be replaced but not removed.
    public boolean secondFactorRemovable() {
        return hasSecondFactor && !platformHost;
    }

    // UC-048 BR-001: A Passkey can be removed while the User Account keeps another sign-in method.
    public boolean passkeyRemovable() {
        return signInMethods > 1;
    }
}
