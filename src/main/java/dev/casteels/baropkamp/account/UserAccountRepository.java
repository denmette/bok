package dev.casteels.baropkamp.account;

import static dev.casteels.baropkamp.db.Tables.USER_ACCOUNT;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

/**
 * Reads and writes User Accounts.
 */
@Repository
public class UserAccountRepository {

    private final DSLContext ctx;

    public UserAccountRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    public Optional<UserAccountSummary> findByEmail(String email) {
        return ctx.select(USER_ACCOUNT.ID, USER_ACCOUNT.NAME, USER_ACCOUNT.EMAIL, USER_ACCOUNT.STATUS)
                .from(USER_ACCOUNT)
                // UC-009 BR-001: Email addresses match ignoring upper and lower case.
                .where(USER_ACCOUNT.EMAIL.equalIgnoreCase(email))
                .fetchOptional(record -> new UserAccountSummary(record.value1(), record.value2(),
                        record.value3(), UserAccountStatus.of(record.value4())));
    }

    /**
     * Inserts a User Account in status invited, without the Platform Host role.
     * @return the id of the new User Account
     */
    public long insertInvited(String name, String email, OffsetDateTime createdAt) {
        return ctx.insertInto(USER_ACCOUNT)
                .set(USER_ACCOUNT.NAME, name)
                .set(USER_ACCOUNT.EMAIL, email)
                .set(USER_ACCOUNT.STATUS, UserAccountStatus.INVITED.value())
                .set(USER_ACCOUNT.PLATFORM_HOST, false)
                .set(USER_ACCOUNT.CREATED_AT, createdAt)
                .returning(USER_ACCOUNT.ID)
                .fetchSingle(USER_ACCOUNT.ID);
    }

    public Optional<Long> findLastSelectedActivity(long id) {
        return ctx.select(USER_ACCOUNT.LAST_SELECTED_ACTIVITY_ID)
                .from(USER_ACCOUNT)
                .where(USER_ACCOUNT.ID.eq(id))
                .fetchOptional(USER_ACCOUNT.LAST_SELECTED_ACTIVITY_ID);
    }

    public boolean isPlatformHost(long id) {
        return ctx.fetchExists(USER_ACCOUNT, USER_ACCOUNT.ID.eq(id).and(USER_ACCOUNT.PLATFORM_HOST.isTrue()));
    }

    public void setLastSignIn(long id, OffsetDateTime signedInAt) {
        ctx.update(USER_ACCOUNT).set(USER_ACCOUNT.LAST_SIGN_IN_AT, signedInAt).where(USER_ACCOUNT.ID.eq(id))
                .execute();
    }

    public void setLastSelectedActivity(long id, long activityId) {
        ctx.update(USER_ACCOUNT).set(USER_ACCOUNT.LAST_SELECTED_ACTIVITY_ID, activityId)
                .where(USER_ACCOUNT.ID.eq(id)).execute();
    }

    /**
     * The active User Accounts that hold the Platform Host role, with their name and email address.
     */
    public List<UserAccountSummary> findActivePlatformHosts() {
        return ctx.select(USER_ACCOUNT.ID, USER_ACCOUNT.NAME, USER_ACCOUNT.EMAIL, USER_ACCOUNT.STATUS)
                .from(USER_ACCOUNT)
                .where(USER_ACCOUNT.PLATFORM_HOST.isTrue())
                .and(USER_ACCOUNT.STATUS.eq(UserAccountStatus.ACTIVE.value()))
                .orderBy(USER_ACCOUNT.ID)
                .fetch(record -> new UserAccountSummary(record.value1(), record.value2(), record.value3(),
                        UserAccountStatus.of(record.value4())));
    }
}
