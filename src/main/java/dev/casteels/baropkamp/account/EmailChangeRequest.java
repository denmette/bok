package dev.casteels.baropkamp.account;

import java.time.OffsetDateTime;

/**
 * The confirmation link of a new email address (UC-048 BR-005).
 * @param usedAt the moment the link changed the email address, or null while it did not
 */
record EmailChangeRequest(long id, long userAccountId, String newEmail, OffsetDateTime expiresAt,
        OffsetDateTime usedAt) {
}
