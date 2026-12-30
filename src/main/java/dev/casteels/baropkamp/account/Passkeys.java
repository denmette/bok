package dev.casteels.baropkamp.account;

import com.webauthn4j.data.attestation.authenticator.AuthenticatorData;
import com.webauthn4j.util.exception.WebAuthnException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.web.webauthn.api.AttestationConveyancePreference;
import org.springframework.security.web.webauthn.api.AuthenticatorAssertionResponse;
import org.springframework.security.web.webauthn.api.AuthenticatorAttestationResponse;
import org.springframework.security.web.webauthn.api.AuthenticatorSelectionCriteria;
import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.ImmutableAuthenticationExtensionsClientInput;
import org.springframework.security.web.webauthn.api.ImmutableAuthenticationExtensionsClientInputs;
import org.springframework.security.web.webauthn.api.PublicKeyCredential;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialCreationOptions;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialParameters;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialRequestOptions;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialRpEntity;
import org.springframework.security.web.webauthn.api.ResidentKeyRequirement;
import org.springframework.security.web.webauthn.api.UserVerificationRequirement;
import org.springframework.security.web.webauthn.jackson.WebauthnJacksonModule;
import org.springframework.security.web.webauthn.management.ImmutablePublicKeyCredentialRequestOptionsRequest;
import org.springframework.security.web.webauthn.management.RelyingPartyAuthenticationRequest;
import org.springframework.security.web.webauthn.management.ImmutableRelyingPartyRegistrationRequest;
import org.springframework.security.web.webauthn.management.RelyingPartyPublicKey;
import org.springframework.security.web.webauthn.management.WebAuthnRelyingPartyOperations;
import org.springframework.security.web.webauthn.management.Webauthn4JRelyingPartyOperations;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

/**
 * The WebAuthn ceremonies of Passkeys through Spring Security (ADR-004): the options the device gets, and the
 * check of what it answers. The relying party is the address of the platform (server settings).
 */
@Component
class Passkeys {

    private static final int USER_HANDLE_BYTES = 64;

    private final PublicKeyCredentialRpEntity relyingPartyEntity;
    private final WebAuthnRelyingPartyOperations relyingParty;
    private final JsonMapper json = JsonMapper.builder().addModule(new WebauthnJacksonModule()).build();
    private final SecureRandom random = new SecureRandom();

    Passkeys(@Value("${baropkamp.passkey.relying-party-id}") String relyingPartyId,
            @Value("${baropkamp.passkey.origin}") String origin, PasskeyUserRepository users,
            PasskeyCredentialRepository credentials) {
        this.relyingPartyEntity = PublicKeyCredentialRpEntity.builder().id(relyingPartyId).name("Bar op Kamp")
                .build();
        this.relyingParty = new Webauthn4JRelyingPartyOperations(users, credentials, relyingPartyEntity,
                Set.of(origin));
    }

    /** A new user handle: 64 random bytes, base64url-encoded (entity model). */
    String newUserHandle() {
        byte[] bytes = new byte[USER_HANDLE_BYTES];
        random.nextBytes(bytes);
        return new Bytes(bytes).toBase64UrlString();
    }

    /**
     * UC-010 step 4: the options to register a Passkey for a User Account, by its user handle and name; the
     * same defaults as Spring Security's own registration, a discoverable Passkey.
     * @param suggestedName the name suggested for the new Passkey (UC-048 BR-007)
     */
    PasskeyRegistration startRegistration(String userHandle, String email, String name, String suggestedName) {
        PublicKeyCredentialCreationOptions options = PublicKeyCredentialCreationOptions.builder()
                .attestation(AttestationConveyancePreference.NONE)
                .pubKeyCredParams(PublicKeyCredentialParameters.EdDSA, PublicKeyCredentialParameters.ES256,
                        PublicKeyCredentialParameters.RS256)
                .authenticatorSelection(AuthenticatorSelectionCriteria.builder()
                        .userVerification(UserVerificationRequirement.PREFERRED)
                        .residentKey(ResidentKeyRequirement.REQUIRED)
                        .build())
                .challenge(Bytes.random())
                .extensions(new ImmutableAuthenticationExtensionsClientInputs(
                        ImmutableAuthenticationExtensionsClientInput.credProps))
                .timeout(Duration.ofMinutes(5))
                .user(PasskeyUserRepository.userEntity(userHandle, email, name))
                .rp(relyingPartyEntity)
                .build();
        return new PasskeyRegistration(options, json.writeValueAsString(options), suggestedName);
    }

    /**
     * UC-010 step 5: checks the Passkey the device registered and stores it, for the User Account whose user
     * handle is stored by now, with its name (UC-048 BR-007).
     * @return the identifier of the Passkey, base64url-encoded
     * @throws PasskeyNotConfirmedException when the answer of the device does not hold (A4)
     */
    String register(PasskeyRegistration registration, String credentialJson, String label) {
        try {
            PublicKeyCredential<AuthenticatorAttestationResponse> credential = json.readValue(credentialJson,
                    credentialType(AuthenticatorAttestationResponse.class));
            relyingParty.registerCredential(new ImmutableRelyingPartyRegistrationRequest(registration.options(),
                    new RelyingPartyPublicKey(credential, label)));
            return credential.getRawId().toBase64UrlString();
        }
        catch (WebAuthnException | JacksonException | IllegalArgumentException ex) {
            throw new PasskeyNotConfirmedException(ex);
        }
    }

    /** UC-011 step 4: the options to sign in with any Passkey of the platform the device holds. */
    PasskeyChallenge startSignIn() {
        PublicKeyCredentialRequestOptions options = relyingParty.createCredentialRequestOptions(
                new ImmutablePublicKeyCredentialRequestOptionsRequest(null));
        return new PasskeyChallenge(options, json.writeValueAsString(options));
    }

    /**
     * UC-011 step 4: what the device answered.
     * @throws PasskeyNotConfirmedException when it is no answer of a device (A8)
     */
    PublicKeyCredential<AuthenticatorAssertionResponse> readAnswer(String credentialJson) {
        try {
            return json.readValue(credentialJson, credentialType(AuthenticatorAssertionResponse.class));
        }
        catch (JacksonException | IllegalArgumentException ex) {
            throw new PasskeyNotConfirmedException(ex);
        }
    }

    /**
     * UC-011 steps 3-4: checks the signature of a known Passkey and stores its new signature counter.
     * @return whether the Passkey is synchronised between devices now
     * @throws PasskeyNotConfirmedException when the Passkey did not confirm the sign-in (A8)
     */
    boolean confirm(PasskeyChallenge challenge, PublicKeyCredential<AuthenticatorAssertionResponse> answer) {
        try {
            relyingParty.authenticate(new RelyingPartyAuthenticationRequest(challenge.options(), answer));
        }
        catch (WebAuthnException | IllegalArgumentException ex) {
            throw new PasskeyNotConfirmedException(ex);
        }
        // byte 32 of the authenticator data holds its flags (WebAuthn, section 6.1)
        return (answer.getResponse().getAuthenticatorData().getBytes()[32] & AuthenticatorData.BIT_BS) != 0;
    }

    private JavaType credentialType(Class<?> response) {
        return json.getTypeFactory().constructParametricType(PublicKeyCredential.class, response);
    }
}
