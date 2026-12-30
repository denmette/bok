package dev.casteels.baropkamp.account;

import java.io.Serializable;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialRequestOptions;

/**
 * UC-011 steps 3-4: the options, with their one-time challenge, a device confirms a Passkey sign-in with.
 * @param optionsJson the options as the browser takes them
 */
public record PasskeyChallenge(PublicKeyCredentialRequestOptions options, String optionsJson)
        implements Serializable {
}
