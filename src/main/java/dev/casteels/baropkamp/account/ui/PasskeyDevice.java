package dev.casteels.baropkamp.account.ui;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * UC-010 steps 3-4, UC-011 steps 3-4: the Passkey device of the Staff User, reached through the browser (WebAuthn). Each
 * method answers with what the device answered, as JSON, or empty when the Staff User did not complete it.
 */
public interface PasskeyDevice {

    /** Asks the device to register a Passkey with the creation options. */
    void register(String optionsJson, Consumer<Optional<String>> answer);

    /** Asks the device to confirm a sign-in with a Passkey, with the request options. */
    void confirm(String optionsJson, Consumer<Optional<String>> answer);

    /**
     * UC-011 step 2: offers the Passkeys the device holds in the autofill of the email field (WebAuthn
     * conditional mediation), until one is chosen or another ceremony starts; answers empty when the device
     * offers no autofill or the offer ended without a choice.
     */
    void autofill(String optionsJson, Consumer<Optional<String>> answer);
}
