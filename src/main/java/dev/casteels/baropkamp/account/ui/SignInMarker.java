package dev.casteels.baropkamp.account.ui;

/**
 * UC-045 A1: remembers in the browser, until it is closed, that a Staff User signed in in it, so the end of the
 * session can be told at the next sign-in.
 */
public interface SignInMarker {

    /** Whether a Staff User signed in in this browser and did not sign out since. */
    boolean signedInHere();

    void markSignedIn();

    /** Forgets the sign-in: at sign-out, or once the end of the session is told. */
    void forgetSignedIn();
}
