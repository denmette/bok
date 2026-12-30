package dev.casteels.baropkamp.account;

import static dev.casteels.baropkamp.db.Tables.INVITATION;
import static dev.casteels.baropkamp.db.Tables.USER_ACCOUNT;

import java.time.OffsetDateTime;
import java.util.Optional;
import org.jooq.DSLContext;
import org.jooq.Record9;
import org.jooq.SelectForUpdateStep;
import org.springframework.stereotype.Repository;

/**
 * Reads and writes the Invitations of User Accounts.
 */
@Repository
public class InvitationRepository {

    private final DSLContext ctx;

    public InvitationRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /**
     * Inserts a valid Invitation; expiresAt lies 14 days after handoverAt.
     * @return the id of the new Invitation
     */
    public long insert(long userAccountId, String tokenHash, OffsetDateTime handoverAt, OffsetDateTime expiresAt) {
        return ctx.insertInto(INVITATION)
                .set(INVITATION.USER_ACCOUNT_ID, userAccountId)
                .set(INVITATION.TOKEN_HASH, tokenHash)
                .set(INVITATION.HANDOVER_AT, handoverAt)
                .set(INVITATION.EXPIRES_AT, expiresAt)
                .returning(INVITATION.ID)
                .fetchSingle(INVITATION.ID);
    }

    /** Makes every valid Invitation of the User Account invalid. */
    public void invalidateValid(long userAccountId, OffsetDateTime invalidatedAt) {
        // UC-043 BR-002: A new Invitation makes every earlier Invitation link invalid at once.
        ctx.update(INVITATION)
                .set(INVITATION.INVALIDATED_AT, invalidatedAt)
                .where(INVITATION.USER_ACCOUNT_ID.eq(userAccountId))
                .and(INVITATION.USED_AT.isNull())
                .and(INVITATION.INVALIDATED_AT.isNull())
                .execute();
    }

    /** The Invitation whose link carries the token with this hash, with its User Account (UC-010 step 2). */
    Optional<InvitationOfAccount> findByTokenHash(String tokenHash) {
        return byTokenHash(tokenHash).fetchOptional(InvitationRepository::invitationOfAccount);
    }

    /**
     * As {@link #findByTokenHash}, and locks the Invitation until the transaction ends, so that it is checked
     * again and used once (UC-010 step 5).
     */
    Optional<InvitationOfAccount> lockByTokenHash(String tokenHash) {
        return byTokenHash(tokenHash).forUpdate().of(INVITATION).fetchOptional(InvitationRepository::invitationOfAccount);
    }

    /** Marks the Invitation as used. */
    void markUsed(long id, OffsetDateTime usedAt) {
        ctx.update(INVITATION).set(INVITATION.USED_AT, usedAt).where(INVITATION.ID.eq(id)).execute();
    }

    private SelectForUpdateStep<Record9<Long, Long, String, String, String, OffsetDateTime, OffsetDateTime,
            OffsetDateTime, Boolean>> byTokenHash(String tokenHash) {
        return ctx.select(INVITATION.ID, INVITATION.USER_ACCOUNT_ID, USER_ACCOUNT.NAME, USER_ACCOUNT.EMAIL,
                        USER_ACCOUNT.STATUS, INVITATION.EXPIRES_AT, INVITATION.USED_AT, INVITATION.INVALIDATED_AT,
                        USER_ACCOUNT.PLATFORM_HOST)
                .from(INVITATION)
                .join(USER_ACCOUNT).on(USER_ACCOUNT.ID.eq(INVITATION.USER_ACCOUNT_ID))
                .where(INVITATION.TOKEN_HASH.eq(tokenHash));
    }

    private static InvitationOfAccount invitationOfAccount(Record9<Long, Long, String, String, String,
            OffsetDateTime, OffsetDateTime, OffsetDateTime, Boolean> record) {
        return new InvitationOfAccount(record.value1(), record.value2(), record.value3(), record.value4(),
                UserAccountStatus.of(record.value5()), record.value6(), record.value7(), record.value8(),
                record.value9());
    }
}
