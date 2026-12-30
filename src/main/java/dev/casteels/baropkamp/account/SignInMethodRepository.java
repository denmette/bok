package dev.casteels.baropkamp.account;

import static dev.casteels.baropkamp.db.Tables.SIGN_IN_METHOD;
import static dev.casteels.baropkamp.db.Tables.USER_ACCOUNT;

import java.time.OffsetDateTime;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

/**
 * Reads the sign-in methods of User Accounts.
 */
@Repository
public class SignInMethodRepository {

    static final String PASSWORD = "Password";

    private final DSLContext ctx;

    public SignInMethodRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /**
     * Whether the User Account has an enabled password sign-in method without a Second Factor.
     */
    public boolean hasPasswordWithoutSecondFactor(long userAccountId) {
        return ctx.fetchExists(SIGN_IN_METHOD, SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId)
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSWORD))
                .and(SIGN_IN_METHOD.ENABLED.isTrue())
                .and(SIGN_IN_METHOD.SECOND_FACTOR_CREDENTIAL.isNull()));
    }

    /**
     * Stores the encrypted secret of the Second Factor with the password sign-in method that has none yet.
     * @return false when the User Account has no such method
     */
    public boolean setSecondFactor(long userAccountId, String encryptedSecret) {
        return ctx.update(SIGN_IN_METHOD)
                .set(SIGN_IN_METHOD.SECOND_FACTOR_CREDENTIAL, encryptedSecret)
                .where(SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSWORD))
                .and(SIGN_IN_METHOD.ENABLED.isTrue())
                .and(SIGN_IN_METHOD.SECOND_FACTOR_CREDENTIAL.isNull())
                .execute() == 1;
    }

    /**
     * The enabled password sign-in method of the User Account with an email address, ignoring case.
     */
    public Optional<PasswordSignInMethod> findEnabledPassword(String email) {
        return ctx.select(USER_ACCOUNT.ID, USER_ACCOUNT.NAME, USER_ACCOUNT.EMAIL, USER_ACCOUNT.STATUS,
                        SIGN_IN_METHOD.CREDENTIAL, SIGN_IN_METHOD.SECOND_FACTOR_CREDENTIAL)
                .from(SIGN_IN_METHOD)
                .join(USER_ACCOUNT).on(USER_ACCOUNT.ID.eq(SIGN_IN_METHOD.USER_ACCOUNT_ID))
                .where(USER_ACCOUNT.EMAIL.equalIgnoreCase(email))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSWORD))
                .and(SIGN_IN_METHOD.ENABLED.isTrue())
                .fetchOptional(record -> new PasswordSignInMethod(record.value1(), record.value2(), record.value3(),
                        UserAccountStatus.of(record.value4()), record.value5(), record.value6()));
    }

    /** The enabled password sign-in method of the User Account (UC-048 step 2). */
    public Optional<PasswordSignInMethod> findEnabledPassword(long userAccountId) {
        return ctx.select(USER_ACCOUNT.ID, USER_ACCOUNT.NAME, USER_ACCOUNT.EMAIL, USER_ACCOUNT.STATUS,
                        SIGN_IN_METHOD.CREDENTIAL, SIGN_IN_METHOD.SECOND_FACTOR_CREDENTIAL)
                .from(SIGN_IN_METHOD)
                .join(USER_ACCOUNT).on(USER_ACCOUNT.ID.eq(SIGN_IN_METHOD.USER_ACCOUNT_ID))
                .where(USER_ACCOUNT.ID.eq(userAccountId))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSWORD))
                .and(SIGN_IN_METHOD.ENABLED.isTrue())
                .fetchOptional(record -> new PasswordSignInMethod(record.value1(), record.value2(), record.value3(),
                        UserAccountStatus.of(record.value4()), record.value5(), record.value6()));
    }

    /** The number of sign-in methods of the User Account, of every kind (UC-048 BR-001). */
    int countSignInMethods(long userAccountId) {
        return ctx.fetchCount(SIGN_IN_METHOD, SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId));
    }

    /** Whether the User Account has a password sign-in method, enabled or not (UC-048 A14). */
    boolean hasPassword(long userAccountId) {
        return ctx.fetchExists(SIGN_IN_METHOD, SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId)
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSWORD)));
    }

    /** Stores the Argon2id hash of a new password (UC-048 step 5); false without an enabled password. */
    boolean updatePassword(long userAccountId, String passwordHash) {
        return ctx.update(SIGN_IN_METHOD)
                .set(SIGN_IN_METHOD.CREDENTIAL, passwordHash)
                .where(SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSWORD))
                .and(SIGN_IN_METHOD.ENABLED.isTrue())
                .execute() == 1;
    }

    /** Replaces the encrypted secret of an existing Second Factor (UC-048 A3); false when there is none. */
    boolean replaceSecondFactor(long userAccountId, String encryptedSecret) {
        return ctx.update(SIGN_IN_METHOD)
                .set(SIGN_IN_METHOD.SECOND_FACTOR_CREDENTIAL, encryptedSecret)
                .where(SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSWORD))
                .and(SIGN_IN_METHOD.ENABLED.isTrue())
                .and(SIGN_IN_METHOD.SECOND_FACTOR_CREDENTIAL.isNotNull())
                .execute() == 1;
    }

    /** Whether the password sign-in method has a Second Factor, enabled or not (UC-051 step 2). */
    boolean hasSecondFactor(long userAccountId) {
        return ctx.fetchExists(SIGN_IN_METHOD, SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId)
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSWORD))
                .and(SIGN_IN_METHOD.SECOND_FACTOR_CREDENTIAL.isNotNull()));
    }

    /** Removes the Second Factor of the password (UC-048 A4, UC-051 step 4); false when there is none. */
    boolean removeSecondFactor(long userAccountId) {
        return ctx.update(SIGN_IN_METHOD)
                .setNull(SIGN_IN_METHOD.SECOND_FACTOR_CREDENTIAL)
                .where(SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSWORD))
                .and(SIGN_IN_METHOD.SECOND_FACTOR_CREDENTIAL.isNotNull())
                .execute() == 1;
    }

    /**
     * Stores an enabled password sign-in method: the Argon2id hash, and the encrypted secret of the Second Factor
     * or null without one (UC-010 step 5).
     */
    void insertPassword(long userAccountId, String passwordHash, String encryptedSecondFactor,
            OffsetDateTime createdAt) {
        ctx.insertInto(SIGN_IN_METHOD)
                .set(SIGN_IN_METHOD.USER_ACCOUNT_ID, userAccountId)
                .set(SIGN_IN_METHOD.METHOD_TYPE, PASSWORD)
                .set(SIGN_IN_METHOD.CREDENTIAL, passwordHash)
                .set(SIGN_IN_METHOD.SECOND_FACTOR_CREDENTIAL, encryptedSecondFactor)
                .set(SIGN_IN_METHOD.ENABLED, true)
                .set(SIGN_IN_METHOD.CREATED_AT, createdAt)
                .execute();
    }
}
