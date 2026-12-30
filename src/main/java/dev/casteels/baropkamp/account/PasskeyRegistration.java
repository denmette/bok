package dev.casteels.baropkamp.account;

import java.io.Serializable;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialCreationOptions;

/**
 * UC-010 steps 3-4, UC-048 A5: the options a device registers a Passkey with, kept until it is stored (UC-010
 * BR-004).
 * @param optionsJson the options as the browser takes them
 * @param suggestedName the browser and operating system it is added on, as UC-011 BR-007 names them (UC-048
 *     BR-007)
 */
public record PasskeyRegistration(PublicKeyCredentialCreationOptions options, String optionsJson,
        String suggestedName) implements Serializable {
}
