package dev.casteels.baropkamp.account;

import java.time.OffsetDateTime;

/**
 * A Passkey as "Mijn account" lists it (UC-048 step 2).
 * @param credentialId the identifier the device sends, which names the Passkey to remove (A8); no database id
 * @param label the name the device gave it, or null when it gave none
 */
public record AccountPasskey(String credentialId, String label, OffsetDateTime addedAt) {
}
