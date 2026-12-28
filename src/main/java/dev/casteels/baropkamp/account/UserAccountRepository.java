package dev.casteels.baropkamp.account;

import static dev.casteels.baropkamp.db.Tables.USER_ACCOUNT;

import java.time.OffsetDateTime;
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
                .set(USER_ACCOUNT.FAILED_SIGN_IN_COUNT, 0)
                .set(USER_ACCOUNT.CREATED_AT, createdAt)
                .returning(USER_ACCOUNT.ID)
                .fetchSingle(USER_ACCOUNT.ID);
    }
}
