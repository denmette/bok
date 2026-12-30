package dev.casteels.baropkamp.account;

import java.time.OffsetDateTime;

/**
 * An Invitation with the User Account it was sent to (UC-010 step 2).
 */
record InvitationOfAccount(long id, long userAccountId, String name, String email, UserAccountStatus status,
        OffsetDateTime expiresAt, OffsetDateTime usedAt, OffsetDateTime invalidatedAt) {

    // UC-010 BR-001: Used once, only before its expiry moment, and not replaced by a newer Invitation.
    boolean isValid(OffsetDateTime now) {
        return usedAt == null && invalidatedAt == null && now.isBefore(expiresAt);
    }
}
