package dev.casteels.baropkamp.account.ui;

import java.util.Optional;

/**
 * The browser a Staff User signs in from: the identifier it holds for known devices (UC-011 BR-006) and what
 * it reports about itself (BR-007), and whether a Staff User signed in in it (UC-045 A1).
 */
public interface Browser {

    Optional<String> deviceIdentifier();

    String userAgent();

    /** Stores the device identifier in the browser for one year. */
    void storeDeviceIdentifier(String identifier);

    /** UC-045 A1: whether a Staff User signed in in this browser and did not sign out since. */
    boolean signedInHere();

    /** Remembers in the browser, until it is closed, that a Staff User signed in in it. */
    void markSignedIn();

    /** Forgets that a Staff User signed in in this browser: at sign-out, or once the end of the session is told. */
    void forgetSignedIn();
}
