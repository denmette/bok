package dev.casteels.baropkamp.account;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import static dev.casteels.baropkamp.db.Tables.USER_ACCOUNT;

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
                // ADR-005: the random public id that names the User Account outside the server
                .set(USER_ACCOUNT.PUBLIC_ID, UUID.randomUUID())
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

    /**
     * Gives the User Account the Platform Host role (UC-049 step 4).
     * @return false when the User Account is not active or invited, or already has the role
     */
    boolean grantPlatformHost(long id) {
        return ctx.update(USER_ACCOUNT)
                .set(USER_ACCOUNT.PLATFORM_HOST, true)
                .where(USER_ACCOUNT.ID.eq(id))
                // UC-049 BR-001: Only an active or invited User Account receives the role.
                .and(USER_ACCOUNT.STATUS.in(UserAccountStatus.ACTIVE.value(), UserAccountStatus.INVITED.value()))
                .and(USER_ACCOUNT.PLATFORM_HOST.isFalse())
                .execute() == 1;
    }

    public void setLastSignIn(long id, OffsetDateTime signedInAt) {
        ctx.update(USER_ACCOUNT).set(USER_ACCOUNT.LAST_SIGN_IN_AT, signedInAt).where(USER_ACCOUNT.ID.eq(id))
                .execute();
    }

    /**
     * Sets an invited User Account to active, with the moment its Invitation was completed (UC-010 step 5).
     * @return false when the User Account is not invited
     */
    boolean activate(long id, OffsetDateTime completedAt) {
        return ctx.update(USER_ACCOUNT)
                .set(USER_ACCOUNT.STATUS, UserAccountStatus.ACTIVE.value())
                .set(USER_ACCOUNT.COMPLETED_AT, completedAt)
                .where(USER_ACCOUNT.ID.eq(id))
                .and(USER_ACCOUNT.STATUS.eq(UserAccountStatus.INVITED.value()))
                .execute() == 1;
    }

    /** Stores the name of the User Account (UC-048 A9). */
    void updateName(long id, String name) {
        ctx.update(USER_ACCOUNT).set(USER_ACCOUNT.NAME, name).where(USER_ACCOUNT.ID.eq(id)).execute();
    }

    /** Stores the email address of the User Account (UC-048 A10 step 4). */
    void updateEmail(long id, String email) {
        ctx.update(USER_ACCOUNT).set(USER_ACCOUNT.EMAIL, email).where(USER_ACCOUNT.ID.eq(id)).execute();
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

    public Optional<UserAccountSummary> findById(long id) {
        return ctx.select(USER_ACCOUNT.ID, USER_ACCOUNT.NAME, USER_ACCOUNT.EMAIL, USER_ACCOUNT.STATUS)
                .from(USER_ACCOUNT)
                .where(USER_ACCOUNT.ID.eq(id))
                .fetchOptional(record -> new UserAccountSummary(record.value1(), record.value2(),
                        record.value3(), UserAccountStatus.of(record.value4())));
    }

    /**
     * The User Accounts whose name or email address contains the search term, ignoring upper and lower case.
     */
    public List<UserAccountSummary> search(String term, int offset, int limit) {
        return ctx.select(USER_ACCOUNT.ID, USER_ACCOUNT.NAME, USER_ACCOUNT.EMAIL, USER_ACCOUNT.STATUS)
                .from(USER_ACCOUNT)
                .where(matches(term))
                .orderBy(USER_ACCOUNT.NAME, USER_ACCOUNT.ID)
                .offset(offset)
                .limit(limit)
                .fetch(record -> new UserAccountSummary(record.value1(), record.value2(), record.value3(),
                        UserAccountStatus.of(record.value4())));
    }

    public int count(String term) {
        return ctx.fetchCount(USER_ACCOUNT, matches(term));
    }

    private static Condition matches(String term) {
        // UC-004 BR-007: Every User Account is found by name or email address, whatever its status; a deleted
        // one has neither and is not found.
        return USER_ACCOUNT.STATUS.ne(UserAccountStatus.DELETED.value())
                .and(USER_ACCOUNT.NAME.containsIgnoreCase(term).or(USER_ACCOUNT.EMAIL.containsIgnoreCase(term)));
    }
}
