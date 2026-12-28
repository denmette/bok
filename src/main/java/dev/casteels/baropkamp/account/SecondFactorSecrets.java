package dev.casteels.baropkamp.account;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * C-024, ADR-003: the secret of a Second Factor is stored only encrypted, with AES-256-GCM under a key from the
 * server settings ({@code baropkamp.second-factor.key}, the 256-bit key in Base64). The stored value is
 * {@code v1:} followed by the nonce and the ciphertext with its tag, in Base64.
 */
@Component
public class SecondFactorSecrets {

    private static final String VERSION = "v1:";
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final SecretKey key;
    private final SecureRandom random = new SecureRandom();

    public SecondFactorSecrets(@Value("${baropkamp.second-factor.key:}") String key) {
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(key.strip());
        }
        catch (IllegalArgumentException ex) {
            throw new IllegalStateException("baropkamp.second-factor.key is not Base64", ex);
        }
        // ADR-003: the application does not start without a valid key
        if (bytes.length != 32) {
            throw new IllegalStateException(
                    "Set baropkamp.second-factor.key (SECOND_FACTOR_KEY) to a 256-bit key in Base64");
        }
        this.key = new SecretKeySpec(bytes, "AES");
    }

    public String encrypt(String secret) {
        byte[] nonce = new byte[NONCE_BYTES];
        random.nextBytes(nonce);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, nonce));
            byte[] ciphertext = cipher.doFinal(secret.getBytes(StandardCharsets.US_ASCII));
            return VERSION + Base64.getEncoder().encodeToString(
                    ByteBuffer.allocate(nonce.length + ciphertext.length).put(nonce).put(ciphertext).array());
        }
        catch (GeneralSecurityException ex) {
            throw new IllegalStateException("The secret could not be encrypted", ex);
        }
    }

    public String decrypt(String stored) {
        if (stored == null || !stored.startsWith(VERSION)) {
            throw new IllegalStateException("Not an encrypted Second Factor secret");
        }
        byte[] bytes = Base64.getDecoder().decode(stored.substring(VERSION.length()));
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, bytes, 0, NONCE_BYTES));
            return new String(cipher.doFinal(bytes, NONCE_BYTES, bytes.length - NONCE_BYTES),
                    StandardCharsets.US_ASCII);
        }
        catch (GeneralSecurityException ex) {
            throw new IllegalStateException("The secret could not be decrypted with this key", ex);
        }
    }
}
