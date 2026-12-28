package dev.casteels.baropkamp.account;

import java.io.Serializable;

/**
 * UC-011 A2 step 3: a password sign-in whose password was right and whose code is still to be entered. Only
 * {@link SignInService} creates one, after checking the password.
 */
public final class PendingSecondFactor implements Serializable {

    private final long userAccountId;
    private final String address;

    PendingSecondFactor(long userAccountId, String address) {
        this.userAccountId = userAccountId;
        this.address = address;
    }

    long userAccountId() {
        return userAccountId;
    }

    String address() {
        return address;
    }
}
