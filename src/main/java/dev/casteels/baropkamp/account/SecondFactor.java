package dev.casteels.baropkamp.account;

import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * The second factor of a password: a time-based one-time code of six digits (RFC 6238, HMAC-SHA1, 30 seconds),
 * from a secret in Base32 (UC-046 BR-003). The code of the previous and the next 30 seconds is accepted as well,
 * for a clock that is a little off (UC-046 BR-001).
 */
public final class SecondFactor {

    private static final String ISSUER = "Bar op Kamp";
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final int STEP_SECONDS = 30;
    private static final int DIGITS = 6;
    private static final String BASE32 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    private SecondFactor() {
    }

    /** UC-046 step 1: a new secret of 160 bits, as RFC 4226 recommends, in Base32. */
    static String newSecret() {
        byte[] bytes = new byte[20];
        RANDOM.nextBytes(bytes);
        return encode(bytes);
    }

    /**
     * UC-046 BR-003: the key URI that authenticator apps and password managers read from the code to scan.
     */
    public static String keyUri(String secret, String email) {
        String label = encode(ISSUER) + ":" + encode(email);
        return "otpauth://totp/" + label + "?secret=" + secret + "&issuer=" + encode(ISSUER)
                + "&algorithm=SHA1&digits=" + DIGITS + "&period=" + STEP_SECONDS;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    static String encode(byte[] bytes) {
        StringBuilder out = new StringBuilder();
        int buffer = 0;
        int bits = 0;
        for (byte b : bytes) {
            buffer = (buffer << 8) | (b & 0xff);
            bits += 8;
            while (bits >= 5) {
                out.append(BASE32.charAt((buffer >> (bits - 5)) & 0x1f));
                bits -= 5;
            }
        }
        if (bits > 0) {
            out.append(BASE32.charAt((buffer << (5 - bits)) & 0x1f));
        }
        return out.toString();
    }

    static boolean matches(String base32Secret, String code, Instant now) {
        if (base32Secret == null || code == null || !code.strip().matches("\\d{" + DIGITS + "}")) {
            return false;
        }
        byte[] key = decode(base32Secret);
        long step = now.getEpochSecond() / STEP_SECONDS;
        boolean matches = false;
        for (long offset = -1; offset <= 1; offset++) {
            // compare every candidate, so that the time does not show which one matched
            matches |= MessageDigest.isEqual(code(key, step + offset).getBytes(), code.strip().getBytes());
        }
        return matches;
    }

    static String code(byte[] key, long step) {
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(ByteBuffer.allocate(8).putLong(step).array());
            int offset = hash[hash.length - 1] & 0x0f;
            int binary = ((hash[offset] & 0x7f) << 24) | ((hash[offset + 1] & 0xff) << 16)
                    | ((hash[offset + 2] & 0xff) << 8) | (hash[offset + 3] & 0xff);
            return String.format("%0" + DIGITS + "d", binary % 1_000_000);
        }
        catch (GeneralSecurityException ex) {
            throw new IllegalStateException("HmacSHA1 is not available", ex);
        }
    }

    static byte[] decode(String base32) {
        String clean = base32.replace("=", "").replace(" ", "").toUpperCase(Locale.ROOT);
        ByteBuffer out = ByteBuffer.allocate(clean.length() * 5 / 8);
        int buffer = 0;
        int bits = 0;
        for (char c : clean.toCharArray()) {
            int value = BASE32.indexOf(c);
            if (value < 0) {
                throw new IllegalArgumentException("Not a Base32 secret");
            }
            buffer = (buffer << 5) | value;
            bits += 5;
            if (bits >= 8) {
                out.put((byte) (buffer >> (bits - 8)));
                bits -= 8;
            }
        }
        return out.array();
    }
}
