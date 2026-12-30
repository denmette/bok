package dev.casteels.baropkamp.account;

import java.io.Serializable;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialCreationOptions;

/**
 * UC-010 steps 3-4: the options a device registers a Passkey with, kept with the Invitation until step 5 (BR-004).
 * @param optionsJson the options as the browser takes them
 */
public record PasskeyRegistration(PublicKeyCredentialCreationOptions options, String optionsJson)
        implements Serializable {
}
