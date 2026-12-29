package dev.casteels.baropkamp.usecase;

import dev.casteels.baropkamp.account.ui.BrowserDevice;
import dev.casteels.baropkamp.account.ui.SignInMarker;
import java.util.Optional;

/**
 * The browser of the Staff User in a scenario: what it reports about itself and the device identifier it keeps
 * (UC-011 BR-006, BR-007), and whether a Staff User signed in in it (UC-045 A1). It takes the place of the real browser, which Browserless does not have.
 */
public class TestBrowser implements BrowserDevice, SignInMarker {

    static final String FIREFOX_ON_MACOS =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_5; rv:128.0) Gecko/20100101 Firefox/128.0";

    private String userAgent = FIREFOX_ON_MACOS;
    private String deviceIdentifier;
    private boolean signedIn;
    private int timesStored;

    @Override
    public Optional<String> deviceIdentifier() {
        return Optional.ofNullable(deviceIdentifier);
    }

    @Override
    public String userAgent() {
        return userAgent;
    }

    @Override
    public void storeDeviceIdentifier(String identifier) {
        deviceIdentifier = identifier;
        timesStored++;
    }

    @Override
    public boolean signedInHere() {
        return signedIn;
    }

    @Override
    public void markSignedIn() {
        signedIn = true;
    }

    @Override
    public void forgetSignedIn() {
        signedIn = false;
    }

    /** Another browser, or a private window: no stored identifier. */
    public void forgetDeviceIdentifier() {
        deviceIdentifier = null;
    }

    /** How often the identifier was stored, each time for a year (UC-011 BR-006). */
    public int timesStored() {
        return timesStored;
    }

    public void reportAs(String userAgent) {
        this.userAgent = userAgent;
    }

    public void reset() {
        userAgent = FIREFOX_ON_MACOS;
        deviceIdentifier = null;
        signedIn = false;
        timesStored = 0;
    }
}
