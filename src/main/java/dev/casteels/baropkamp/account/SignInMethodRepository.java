package dev.casteels.baropkamp.account;

import static dev.casteels.baropkamp.db.Tables.SIGN_IN_METHOD;
import static dev.casteels.baropkamp.db.Tables.USER_ACCOUNT;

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
}
