package dev.casteels.baropkamp.account;

import static dev.casteels.baropkamp.db.Tables.PASSWORD_SIGN_IN_BLOCK;
import static dev.casteels.baropkamp.db.Tables.PASSWORD_SIGN_IN_FAILURE;

import java.time.OffsetDateTime;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

/**
 * The failed password sign-ins and blocks per email address (UC-011 BR-002). Addresses are stored in lower case.
 */
@Repository
public class PasswordSignInGuardRepository {

    private final DSLContext ctx;

    public PasswordSignInGuardRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    public boolean isBlocked(String emailAddress, OffsetDateTime now) {
        // UC-011 BR-002: An attempt is blocked while it is before the end of the block.
        return ctx.fetchExists(PASSWORD_SIGN_IN_BLOCK, PASSWORD_SIGN_IN_BLOCK.EMAIL_ADDRESS.eq(emailAddress)
                .and(PASSWORD_SIGN_IN_BLOCK.BLOCKED_UNTIL.gt(now)));
    }

    /** Removes the block of an address that has passed, and the failures that no longer count. */
    public void removePassed(String emailAddress, OffsetDateTime failuresBefore, OffsetDateTime now) {
        ctx.deleteFrom(PASSWORD_SIGN_IN_BLOCK)
                .where(PASSWORD_SIGN_IN_BLOCK.EMAIL_ADDRESS.eq(emailAddress))
                .and(PASSWORD_SIGN_IN_BLOCK.BLOCKED_UNTIL.le(now))
                .execute();
        // UC-011 BR-002: A failure 15 minutes old or older no longer counts.
        ctx.deleteFrom(PASSWORD_SIGN_IN_FAILURE)
                .where(PASSWORD_SIGN_IN_FAILURE.EMAIL_ADDRESS.eq(emailAddress))
                .and(PASSWORD_SIGN_IN_FAILURE.FAILED_AT.le(failuresBefore))
                .execute();
    }

    /**
     * Locks the email address until the transaction ends, so that two attempts for it at once are counted one
     * after the other.
     */
    public void lock(String emailAddress) {
        ctx.select(DSL.function("pg_advisory_xact_lock", Object.class,
                DSL.function("hashtext", Integer.class, DSL.val(emailAddress)))).fetch();
    }

    public int countFailures(String emailAddress) {
        return ctx.fetchCount(PASSWORD_SIGN_IN_FAILURE, PASSWORD_SIGN_IN_FAILURE.EMAIL_ADDRESS.eq(emailAddress));
    }

    public void insertFailure(String emailAddress, OffsetDateTime failedAt) {
        ctx.insertInto(PASSWORD_SIGN_IN_FAILURE)
                .set(PASSWORD_SIGN_IN_FAILURE.EMAIL_ADDRESS, emailAddress)
                .set(PASSWORD_SIGN_IN_FAILURE.FAILED_AT, failedAt)
                .execute();
    }

    public void removeFailures(String emailAddress) {
        ctx.deleteFrom(PASSWORD_SIGN_IN_FAILURE)
                .where(PASSWORD_SIGN_IN_FAILURE.EMAIL_ADDRESS.eq(emailAddress))
                .execute();
    }

    public void insertBlock(String emailAddress, OffsetDateTime blockedUntil) {
        ctx.insertInto(PASSWORD_SIGN_IN_BLOCK)
                .set(PASSWORD_SIGN_IN_BLOCK.EMAIL_ADDRESS, emailAddress)
                .set(PASSWORD_SIGN_IN_BLOCK.BLOCKED_UNTIL, blockedUntil)
                .onConflict(PASSWORD_SIGN_IN_BLOCK.EMAIL_ADDRESS)
                .doUpdate()
                .set(PASSWORD_SIGN_IN_BLOCK.BLOCKED_UNTIL, blockedUntil)
                .execute();
    }
}
