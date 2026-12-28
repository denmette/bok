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
     * Inserts a valid Invitation; expiresAt lies 14 days after sentAt.
     * @return the id of the new Invitation
     */
    public long insert(long userAccountId, String tokenHash, OffsetDateTime sentAt, OffsetDateTime expiresAt) {
        return ctx.insertInto(INVITATION)
                .set(INVITATION.USER_ACCOUNT_ID, userAccountId)
                .set(INVITATION.TOKEN_HASH, tokenHash)
                .set(INVITATION.SENT_AT, sentAt)
                .set(INVITATION.EXPIRES_AT, expiresAt)
                .returning(INVITATION.ID)
                .fetchSingle(INVITATION.ID);
    }
}
