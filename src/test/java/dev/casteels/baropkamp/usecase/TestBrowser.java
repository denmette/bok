package dev.casteels.baropkamp.usecase;

import dev.casteels.baropkamp.account.ui.BrowserDevice;
import dev.casteels.baropkamp.account.ui.PasskeyDevice;
import dev.casteels.baropkamp.account.ui.SignInMarker;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * The browser of the Staff User in a scenario: what it reports about itself and the device identifier it keeps
 * (UC-011 BR-006, BR-007), whether a Staff User signed in in it (UC-045 A1), and the Passkey device it reaches
 * (UC-010 steps 3-4, UC-011 steps 3-4). It takes the place of the real browser, which Browserless does not have.
 */
public class TestBrowser implements BrowserDevice, SignInMarker, PasskeyDevice {

    static final String FIREFOX_ON_MACOS =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_5; rv:128.0) Gecko/20100101 Firefox/128.0";

    private String userAgent = FIREFOX_ON_MACOS;
    private String deviceIdentifier;
    private boolean signedIn;
    private int timesStored;
    private final TestAuthenticator authenticator = new TestAuthenticator();
    private String autofillOptions;
    private Consumer<Optional<String>> autofillAnswer;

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

    @Override
    public void register(String optionsJson, Consumer<Optional<String>> answer) {
        answer.accept(authenticator.register(optionsJson));
    }

    @Override
    public void confirm(String optionsJson, Consumer<Optional<String>> answer) {
        endAutofill();
        answer.accept(authenticator.confirm(optionsJson));
    }

    @Override
    public void autofill(String optionsJson, Consumer<Optional<String>> answer) {
        endAutofill();
        autofillOptions = optionsJson;
        autofillAnswer = answer;
    }

    /** Whether the email field offers the Passkeys of the device in its autofill (UC-011 step 2). */
    public boolean offersPasskeyAutofill() {
        return autofillAnswer != null;
    }

    /** The Staff User chooses the Passkey the device offers in the autofill of the email field. */
    public void choosePasskeyFromAutofill() {
        Consumer<Optional<String>> answer = autofillAnswer;
        String options = autofillOptions;
        autofillAnswer = null;
        answer.accept(authenticator.confirm(options));
    }

    // as in the browser, another ceremony ends a pending autofill without a choice
    private void endAutofill() {
        Consumer<Optional<String>> answer = autofillAnswer;
        autofillAnswer = null;
        if (answer != null) {
            answer.accept(Optional.empty());
        }
    }

    /** The Passkey device this browser reaches. */
    public TestAuthenticator authenticator() {
        return authenticator;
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
        autofillOptions = null;
        autofillAnswer = null;
        authenticator.reset();
    }
}
