package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import jakarta.servlet.http.Cookie;
import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.Consumer;
import org.springframework.stereotype.Component;

/**
 * The browser of the current request, with the device identifier in a cookie of one year, the sign-in in a
 * cookie of the browser session, and the Passkey device through WebAuthn.
 */
@Component
class VaadinBrowser implements BrowserDevice, SignInMarker, PasskeyDevice {

    // the WebAuthn JSON of Spring Security's own spring-security-webauthn.js, in base64url
    private static final String WEBAUTHN = """
            const encode = buffer => btoa(String.fromCharCode(...new Uint8Array(buffer)))
                .replace(/=/g, '').replace(/\\+/g, '-').replace(/\\//g, '_');
            const decode = text => Uint8Array.from(atob(text.replace(/-/g, '+').replace(/_/g, '/')),
                character => character.charCodeAt(0)).buffer;
            const options = JSON.parse($0);
            options.challenge = decode(options.challenge);
            """;
    private static final String REGISTER = WEBAUTHN + """
            options.user.id = decode(options.user.id);
            options.excludeCredentials = (options.excludeCredentials || [])
                .map(credential => ({ ...credential, id: decode(credential.id) }));
            return navigator.credentials.create({ publicKey: options }).then(credential => JSON.stringify({
                id: credential.id,
                rawId: encode(credential.rawId),
                response: {
                    attestationObject: encode(credential.response.attestationObject),
                    clientDataJSON: encode(credential.response.clientDataJSON),
                    transports: credential.response.getTransports ? credential.response.getTransports() : []
                },
                type: credential.type,
                clientExtensionResults: credential.getClientExtensionResults(),
                authenticatorAttachment: credential.authenticatorAttachment
            }));
            """;
    private static final String CONFIRM = WEBAUTHN + """
            options.allowCredentials = (options.allowCredentials || [])
                .map(credential => ({ ...credential, id: decode(credential.id) }));
            return navigator.credentials.get({ publicKey: options }).then(credential => JSON.stringify({
                id: credential.id,
                rawId: encode(credential.rawId),
                response: {
                    authenticatorData: encode(credential.response.authenticatorData),
                    clientDataJSON: encode(credential.response.clientDataJSON),
                    signature: encode(credential.response.signature),
                    userHandle: credential.response.userHandle ? encode(credential.response.userHandle) : undefined
                },
                type: credential.type,
                clientExtensionResults: credential.getClientExtensionResults(),
                authenticatorAttachment: credential.authenticatorAttachment
            }));
            """;

    static final String COOKIE = "bok-device";
    static final String SIGNED_IN_COOKIE = "bok-signed-in";

    @Override
    public Optional<String> deviceIdentifier() {
        return cookie(COOKIE);
    }

    private static Optional<String> cookie(String name) {
        Cookie[] cookies = VaadinRequest.getCurrent().getCookies();
        return cookies == null ? Optional.empty() : Arrays.stream(cookies)
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }

    @Override
    public boolean signedInHere() {
        return cookie(SIGNED_IN_COOKIE).isPresent();
    }

    @Override
    public void markSignedIn() {
        // a cookie of the browser session: closing the browser forgets it
        VaadinResponse.getCurrent().addCookie(cookie(SIGNED_IN_COOKIE, "1", -1));
    }

    @Override
    public void forgetSignedIn() {
        VaadinResponse.getCurrent().addCookie(cookie(SIGNED_IN_COOKIE, "", 0));
    }

    private static Cookie cookie(String name, String value, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setMaxAge(maxAge);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(VaadinRequest.getCurrent().isSecure());
        cookie.setAttribute("SameSite", "Lax");
        return cookie;
    }

    @Override
    public String userAgent() {
        return VaadinRequest.getCurrent().getHeader("User-Agent");
    }

    @Override
    public void register(String optionsJson, Consumer<Optional<String>> answer) {
        run(REGISTER, optionsJson, answer);
    }

    @Override
    public void confirm(String optionsJson, Consumer<Optional<String>> answer) {
        run(CONFIRM, optionsJson, answer);
    }

    // a refusal or a cancel on the device rejects the promise: the Staff User did not complete it
    private static void run(String script, String optionsJson, Consumer<Optional<String>> answer) {
        UI.getCurrent().getPage().executeJs(script, optionsJson)
                .then(String.class, json -> answer.accept(Optional.of(json)), error -> answer.accept(Optional.empty()));
    }

    @Override
    public void storeDeviceIdentifier(String identifier) {
        // UC-011 BR-006: The identifier is stored in the browser for one year.
        VaadinResponse.getCurrent().addCookie(cookie(COOKIE, identifier, (int) Duration.ofDays(365).toSeconds()));
    }
}
