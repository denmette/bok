package dev.casteels.baropkamp.usecase;

import com.webauthn4j.converter.AttestationObjectConverter;
import com.webauthn4j.converter.AuthenticatorDataConverter;
import com.webauthn4j.converter.util.ObjectConverter;
import com.webauthn4j.data.attestation.AttestationObject;
import com.webauthn4j.data.attestation.authenticator.AAGUID;
import com.webauthn4j.data.attestation.authenticator.AttestedCredentialData;
import com.webauthn4j.data.attestation.authenticator.AuthenticatorData;
import com.webauthn4j.data.attestation.authenticator.EC2COSEKey;
import com.webauthn4j.data.attestation.statement.COSEAlgorithmIdentifier;
import com.webauthn4j.data.attestation.statement.NoneAttestationStatement;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The Passkey device of the Staff User in a scenario: a platform authenticator that holds one Passkey (ES256, no
 * attestation) and answers the WebAuthn ceremonies as the browser of {@code VaadinBrowser} does, at the origin of
 * the test settings. It takes the place of the real device, which Browserless does not have.
 */
public class TestAuthenticator {

    /** What the Staff User does when the device asks to register or confirm a Passkey. */
    public enum Behaviour {
        /** Registers or confirms the Passkey. */
        COMPLETE,
        /** Cancels on the device: the browser gets no answer. */
        CANCEL,
        /** Answers with a signature that does not belong to the Passkey. */
        WRONG_SIGNATURE
    }

    private static final String ORIGIN = "http://localhost:8080";
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private final ObjectConverter converter = new ObjectConverter();
    private final JsonMapper json = JsonMapper.builder().build();
    private final SecureRandom random = new SecureRandom();

    private Behaviour behaviour = Behaviour.COMPLETE;
    private byte[] credentialId;
    private KeyPair keys;
    private byte[] userHandle;
    private long signatureCount;
    private Runnable whileRegistering = () -> { };

    public void behave(Behaviour behaviour) {
        this.behaviour = behaviour;
    }

    /**
     * A Passkey of the test data on the device: its identifier, private key (PKCS #8) and user handle, in
     * base64url, and the signature counter the platform stored for it.
     */
    public void holdPasskey(String id, String privateKey, String handle, long counter) {
        try {
            KeyFactory factory = KeyFactory.getInstance("EC");
            PrivateKey key = factory.generatePrivate(new PKCS8EncodedKeySpec(DECODER.decode(privateKey)));
            keys = new KeyPair(null, key);
        }
        catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        }
        credentialId = DECODER.decode(id);
        userHandle = DECODER.decode(handle);
        signatureCount = counter;
    }

    /** A Passkey for this relying party that the platform never registered. */
    public void createUnknownPasskey() {
        byte[] handle = new byte[64];
        random.nextBytes(handle);
        newPasskey(handle);
    }

    /** Something that happens elsewhere while the Staff User registers a Passkey on the device. */
    public void whileRegistering(Runnable action) {
        whileRegistering = action;
    }

    /** The identifier of the Passkey on the device, in base64url. */
    public String credentialId() {
        return ENCODER.encodeToString(credentialId);
    }

    /** The public key of the Passkey on the device, as COSE key in base64url. */
    public String publicKey() {
        return ENCODER.encodeToString(converter.getCborConverter().writeValueAsBytes(
                EC2COSEKey.create((ECPublicKey) keys.getPublic(), COSEAlgorithmIdentifier.ES256)));
    }

    /** The user handle the device keeps with the Passkey, in base64url. */
    public String userHandle() {
        return ENCODER.encodeToString(userHandle);
    }

    /** The signature counter the device reported last. */
    public long signatureCount() {
        return signatureCount;
    }

    public void reset() {
        behaviour = Behaviour.COMPLETE;
        credentialId = null;
        keys = null;
        userHandle = null;
        signatureCount = 0;
        whileRegistering = () -> { };
    }

    /** navigator.credentials.create: registers a new Passkey with the creation options. */
    public Optional<String> register(String optionsJson) {
        if (behaviour == Behaviour.CANCEL) {
            return Optional.empty();
        }
        JsonNode options = json.readTree(optionsJson);
        newPasskey(DECODER.decode(options.get("user").get("id").asString()));
        byte[] clientData = clientData("webauthn.create", options.get("challenge").asString());
        String relyingPartyId = options.get("rp").get("id").asString();
        AuthenticatorData<?> data = new AuthenticatorData<>(sha256(relyingPartyId.getBytes(StandardCharsets.UTF_8)),
                (byte) (AuthenticatorData.BIT_UP | AuthenticatorData.BIT_UV | AuthenticatorData.BIT_AT), 0,
                new AttestedCredentialData(AAGUID.ZERO, credentialId, EC2COSEKey.create(
                        (ECPublicKey) keys.getPublic(), COSEAlgorithmIdentifier.ES256)));
        @SuppressWarnings({ "unchecked", "rawtypes" })
        byte[] attestationObject = new AttestationObjectConverter(converter).convertToBytes(
                new AttestationObject((AuthenticatorData) data, new NoneAttestationStatement()));
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("attestationObject", ENCODER.encodeToString(attestationObject));
        response.put("clientDataJSON", ENCODER.encodeToString(clientData));
        response.put("transports", List.of("internal"));
        whileRegistering.run();
        return Optional.of(credential(response));
    }

    /** navigator.credentials.get: confirms a sign-in with the Passkey on the device. */
    public Optional<String> confirm(String optionsJson) {
        if (behaviour == Behaviour.CANCEL || credentialId == null) {
            return Optional.empty();
        }
        JsonNode options = json.readTree(optionsJson);
        byte[] clientData = clientData("webauthn.get", options.get("challenge").asString());
        signatureCount++;
        byte[] authenticatorData = new AuthenticatorDataConverter(converter).convert(new AuthenticatorData<>(
                sha256(options.get("rpId").asString().getBytes(StandardCharsets.UTF_8)),
                (byte) (AuthenticatorData.BIT_UP | AuthenticatorData.BIT_UV), signatureCount));
        byte[] signed = concat(authenticatorData, sha256(clientData));
        if (behaviour == Behaviour.WRONG_SIGNATURE) {
            signed = concat(signed, new byte[] { 1 });
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("authenticatorData", ENCODER.encodeToString(authenticatorData));
        response.put("clientDataJSON", ENCODER.encodeToString(clientData));
        response.put("signature", ENCODER.encodeToString(sign(signed)));
        response.put("userHandle", ENCODER.encodeToString(userHandle));
        return Optional.of(credential(response));
    }

    private void newPasskey(byte[] handle) {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
            generator.initialize(new ECGenParameterSpec("secp256r1"));
            keys = generator.generateKeyPair();
        }
        catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        }
        credentialId = new byte[16];
        random.nextBytes(credentialId);
        userHandle = handle;
        signatureCount = 0;
    }

    private String credential(Map<String, Object> response) {
        Map<String, Object> credential = new LinkedHashMap<>();
        credential.put("id", ENCODER.encodeToString(credentialId));
        credential.put("rawId", ENCODER.encodeToString(credentialId));
        credential.put("response", response);
        credential.put("type", "public-key");
        credential.put("clientExtensionResults", Map.of());
        credential.put("authenticatorAttachment", "platform");
        return json.writeValueAsString(credential);
    }

    private byte[] clientData(String type, String challenge) {
        return json.writeValueAsBytes(Map.of("type", type, "challenge", challenge, "origin", ORIGIN,
                "crossOrigin", false));
    }

    private byte[] sign(byte[] data) {
        try {
            Signature signature = Signature.getInstance("SHA256withECDSA");
            signature.initSign(keys.getPrivate());
            signature.update(data);
            return signature.sign();
        }
        catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static byte[] sha256(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(data);
        }
        catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static byte[] concat(byte[] first, byte[] second) {
        byte[] result = new byte[first.length + second.length];
        System.arraycopy(first, 0, result, 0, first.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }
}
