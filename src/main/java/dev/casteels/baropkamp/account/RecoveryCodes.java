package dev.casteels.baropkamp.account;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;

/**
 * The Recovery Codes of a Second Factor (UC-046 BR-004): made at random, shown once, kept only as a SHA-256 hash.
 * A fast hash suffices, as each code is 10 random characters (about 50 bits) and is used only with the password.
 */
@Component
class RecoveryCodes {

    // letters and digits without the ones that are easily mixed up: 0 and o, 1, i and l
    private static final String ALPHABET = "abcdefghjkmnpqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final RecoveryCodeRepository repository;

    RecoveryCodes(RecoveryCodeRepository repository) {
        this.repository = repository;
    }

    /**
     * UC-046 BR-004: a new set of the Second Factor of the User Account, which voids the earlier set.
     * @return the codes, to show once
     */
    List<String> newSet(long userAccountId, OffsetDateTime now) {
        // UC-046 BR-004: 10 Recovery Codes, each 10 random letters and digits, stored only as a hash.
        List<String> codes = IntStream.range(0, 10).mapToObj(i -> newCode()).toList();
        if (!repository.replace(userAccountId, codes.stream().map(RecoveryCodes::hash).toList(), now)) {
            throw new IllegalStateException("User Account " + userAccountId + " has no Second Factor");
        }
        return codes;
    }

    /** UC-011 A14 step 2-3: uses the entered code; false for a used, voided or unknown code. */
    boolean use(long userAccountId, String entered, OffsetDateTime now) {
        return repository.use(userAccountId, hash(entered == null ? "" : entered), now);
    }

    int countUnused(long userAccountId) {
        return repository.countUnused(userAccountId);
    }

    /** UC-048 A4, UC-051 BR-003: removing or resetting the Second Factor voids every code. */
    void voidAll(long userAccountId) {
        repository.deleteAll(userAccountId);
    }

    private static String newCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }

    // UC-011 BR-011: A code is entered ignoring upper and lower case, spaces and hyphens.
    static String hash(String code) {
        return InvitationToken.hash(code.replaceAll("[\\s-]", "").toLowerCase(Locale.ROOT));
    }
}
