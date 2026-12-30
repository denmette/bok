package dev.casteels.baropkamp.account;

import static dev.casteels.baropkamp.db.Tables.EMAIL_CHANGE_REQUEST;

import java.time.OffsetDateTime;
import java.util.Optional;
import org.jooq.DSLContext;
import org.jooq.Records;
import org.springframework.stereotype.Repository;

/**
 * Reads and writes the confirmation links of new email addresses (UC-048 A10, BR-005).
 */
@Repository
class EmailChangeRequestRepository {

    private final DSLContext ctx;

    EmailChangeRequestRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /** Records the request whose email the Email Service accepted, in place of the earlier open one. */
    void replace(long userAccountId, String newEmail, String tokenHash, OffsetDateTime requestedAt,
            OffsetDateTime expiresAt, String deviceDescription) {
        // UC-048 BR-005: A new email change makes the link of the earlier one invalid.
        ctx.deleteFrom(EMAIL_CHANGE_REQUEST)
                .where(EMAIL_CHANGE_REQUEST.USER_ACCOUNT_ID.eq(userAccountId))
                .and(EMAIL_CHANGE_REQUEST.USED_AT.isNull())
                .execute();
        ctx.insertInto(EMAIL_CHANGE_REQUEST)
                .set(EMAIL_CHANGE_REQUEST.USER_ACCOUNT_ID, userAccountId)
                .set(EMAIL_CHANGE_REQUEST.NEW_EMAIL, newEmail)
                .set(EMAIL_CHANGE_REQUEST.TOKEN_HASH, tokenHash)
                .set(EMAIL_CHANGE_REQUEST.REQUESTED_AT, requestedAt)
                .set(EMAIL_CHANGE_REQUEST.EXPIRES_AT, expiresAt)
                .set(EMAIL_CHANGE_REQUEST.DEVICE_DESCRIPTION, deviceDescription)
                .execute();
    }

    /** The request whose link carries the token with this hash, locked until the transaction ends. */
    Optional<EmailChangeRequest> lockByTokenHash(String tokenHash) {
        return ctx.select(EMAIL_CHANGE_REQUEST.ID, EMAIL_CHANGE_REQUEST.USER_ACCOUNT_ID,
                        EMAIL_CHANGE_REQUEST.NEW_EMAIL, EMAIL_CHANGE_REQUEST.EXPIRES_AT, EMAIL_CHANGE_REQUEST.USED_AT,
                        EMAIL_CHANGE_REQUEST.DEVICE_DESCRIPTION)
                .from(EMAIL_CHANGE_REQUEST)
                .where(EMAIL_CHANGE_REQUEST.TOKEN_HASH.eq(tokenHash))
                .forUpdate()
                .fetchOptional(Records.mapping(EmailChangeRequest::new));
    }

    void markUsed(long id, OffsetDateTime usedAt) {
        ctx.update(EMAIL_CHANGE_REQUEST).set(EMAIL_CHANGE_REQUEST.USED_AT, usedAt)
                .where(EMAIL_CHANGE_REQUEST.ID.eq(id)).execute();
    }
}
