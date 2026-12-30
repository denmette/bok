package dev.casteels.baropkamp.account;

import java.time.OffsetDateTime;

/**
 * A Passkey as "Mijn account" lists it (UC-048 step 2).
 * @param credentialId the identifier the device sends, which names the Passkey to remove (A8) or rename (A18); no
 *     database id
 * @param label the name of the Passkey (BR-007), or null for one stored before that rule without a name
 * @param lastUsedAt the moment of its last sign-in, or null before its first one
 */
public record AccountPasskey(String credentialId, String label, OffsetDateTime addedAt, OffsetDateTime lastUsedAt) {
}
