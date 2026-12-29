package dev.casteels.baropkamp.account;

import static dev.casteels.baropkamp.db.Tables.INVITATION;

import java.time.OffsetDateTime;
import org.jooq.DSLContext;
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
}
