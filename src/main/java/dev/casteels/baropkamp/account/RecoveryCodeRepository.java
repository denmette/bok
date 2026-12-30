package dev.casteels.baropkamp.account;

import static dev.casteels.baropkamp.db.Tables.RECOVERY_CODE;
import static dev.casteels.baropkamp.db.Tables.SIGN_IN_METHOD;

import java.time.OffsetDateTime;
import java.util.List;
import org.jooq.DSLContext;
import org.jooq.Record1;
import org.jooq.Select;
import org.springframework.stereotype.Repository;

/**
 * The Recovery Codes of the Second Factor of the password sign-in method of a User Account, stored only as hashes
 * (UC-046 BR-004).
 */
@Repository
class RecoveryCodeRepository {

    private final DSLContext ctx;

    RecoveryCodeRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /**
     * Stores a new set in place of every earlier code (UC-046 BR-004, UC-048 A3, A17).
     * @return false when the password sign-in method has no Second Factor
     */
    boolean replace(long userAccountId, List<String> codeHashes, OffsetDateTime createdAt) {
        Long methodId = ctx.select(SIGN_IN_METHOD.ID).from(SIGN_IN_METHOD)
                .where(SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(SignInMethodRepository.PASSWORD))
                // entity model: a Recovery Code belongs only to a password whose Second Factor is set
                .and(SIGN_IN_METHOD.SECOND_FACTOR_CREDENTIAL.isNotNull())
                .fetchOptional(SIGN_IN_METHOD.ID).orElse(null);
        if (methodId == null) {
            return false;
        }
        // UC-046 BR-004: A new set voids every code of the earlier set.
        ctx.deleteFrom(RECOVERY_CODE).where(RECOVERY_CODE.SIGN_IN_METHOD_ID.eq(methodId)).execute();
        var insert = ctx.insertInto(RECOVERY_CODE, RECOVERY_CODE.SIGN_IN_METHOD_ID, RECOVERY_CODE.CODE_HASH,
                RECOVERY_CODE.CREATED_AT);
        for (String hash : codeHashes) {
            insert = insert.values(methodId, hash, createdAt);
        }
        insert.execute();
        return true;
    }

    /** Voids every code of the password sign-in method (UC-048 A4, UC-051 BR-003). */
    void deleteAll(long userAccountId) {
        ctx.deleteFrom(RECOVERY_CODE).where(RECOVERY_CODE.SIGN_IN_METHOD_ID.eq(passwordMethod(userAccountId)))
                .execute();
    }

    /** The number of codes not used yet (UC-048 step 2, UC-011 BR-011). */
    int countUnused(long userAccountId) {
        return ctx.fetchCount(RECOVERY_CODE, RECOVERY_CODE.SIGN_IN_METHOD_ID.eq(passwordMethod(userAccountId))
                .and(RECOVERY_CODE.USED_AT.isNull()));
    }

    /**
     * Uses an unused code of the current set (UC-011 A14 step 3).
     * @return false for a used, voided or unknown code
     */
    boolean use(long userAccountId, String codeHash, OffsetDateTime usedAt) {
        return ctx.update(RECOVERY_CODE)
                .set(RECOVERY_CODE.USED_AT, usedAt)
                .where(RECOVERY_CODE.SIGN_IN_METHOD_ID.eq(passwordMethod(userAccountId)))
                .and(RECOVERY_CODE.CODE_HASH.eq(codeHash))
                // UC-011 BR-011: A code is used up by its sign-in and never signs in again.
                .and(RECOVERY_CODE.USED_AT.isNull())
                .execute() == 1;
    }

    private Select<Record1<Long>> passwordMethod(long userAccountId) {
        return ctx.select(SIGN_IN_METHOD.ID).from(SIGN_IN_METHOD)
                .where(SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(SignInMethodRepository.PASSWORD));
    }
}
