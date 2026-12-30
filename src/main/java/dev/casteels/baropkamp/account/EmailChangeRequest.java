package dev.casteels.baropkamp.account;

import java.time.OffsetDateTime;

/**
 * The confirmation link of a new email address (UC-048 BR-005).
 * @param usedAt the moment the link changed the email address, or null while it did not
 * @param deviceDescription the device the change was requested from, as UC-011 BR-007 names it (BR-003)
 */
record EmailChangeRequest(long id, long userAccountId, String newEmail, OffsetDateTime expiresAt,
        OffsetDateTime usedAt, String deviceDescription) {
}
