package dev.casteels.baropkamp.account;

import static dev.casteels.baropkamp.db.Tables.USER_ACCOUNT;

import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.ImmutablePublicKeyCredentialUserEntity;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialUserEntity;
import org.springframework.security.web.webauthn.management.PublicKeyCredentialUserEntityRepository;
import org.springframework.stereotype.Repository;

/**
 * The User Accounts as a Passkey device knows them (ADR-004): by their random user handle, with the email address
 * as username and the name to show, never by their id (entity model). The user handle is stored with the first Passkey (UC-010 step 5),
 * so Spring Security never creates one here.
 */
@Repository
class PasskeyUserRepository implements PublicKeyCredentialUserEntityRepository {

    private final DSLContext ctx;

    PasskeyUserRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /** The user handle of the User Account, base64url-encoded; empty before its first Passkey. */
    Optional<String> findUserHandle(long userAccountId) {
        return ctx.select(USER_ACCOUNT.PASSKEY_USER_HANDLE).from(USER_ACCOUNT)
                .where(USER_ACCOUNT.ID.eq(userAccountId))
                .fetchOptional(USER_ACCOUNT.PASSKEY_USER_HANDLE);
    }

    /** Stores the user handle with the first Passkey of the User Account; keeps a handle it already has. */
    void storeUserHandle(long userAccountId, String userHandle) {
        ctx.update(USER_ACCOUNT)
                .set(USER_ACCOUNT.PASSKEY_USER_HANDLE, userHandle)
                .where(USER_ACCOUNT.ID.eq(userAccountId))
                .and(USER_ACCOUNT.PASSKEY_USER_HANDLE.isNull())
                .execute();
    }

    @Override
    public PublicKeyCredentialUserEntity findById(Bytes id) {
        return ctx.select(USER_ACCOUNT.PASSKEY_USER_HANDLE, USER_ACCOUNT.EMAIL, USER_ACCOUNT.NAME).from(USER_ACCOUNT)
                .where(USER_ACCOUNT.PASSKEY_USER_HANDLE.eq(id.toBase64UrlString()))
                .fetchOptional(record -> userEntity(record.value1(), record.value2(), record.value3()))
                .orElse(null);
    }

    /** The User Account with an email address, ignoring case; null before its first Passkey. */
    @Override
    public PublicKeyCredentialUserEntity findByUsername(String email) {
        return ctx.select(USER_ACCOUNT.PASSKEY_USER_HANDLE, USER_ACCOUNT.EMAIL, USER_ACCOUNT.NAME).from(USER_ACCOUNT)
                .where(USER_ACCOUNT.EMAIL.equalIgnoreCase(email))
                .and(USER_ACCOUNT.PASSKEY_USER_HANDLE.isNotNull())
                .fetchOptional(record -> userEntity(record.value1(), record.value2(), record.value3()))
                .orElse(null);
    }

    /** Not used: the user handle is stored with the first Passkey, by {@link #storeUserHandle}. */
    @Override
    public void save(PublicKeyCredentialUserEntity userEntity) {
        throw new UnsupportedOperationException("The user handle is stored with the first Passkey");
    }

    /** Not used: a user handle stays with its User Account until the User Account is deleted. */
    @Override
    public void delete(Bytes id) {
        throw new UnsupportedOperationException("The user handle stays until the User Account is deleted");
    }

    static PublicKeyCredentialUserEntity userEntity(String userHandle, String email, String name) {
        return ImmutablePublicKeyCredentialUserEntity.builder()
                .id(Bytes.fromBase64(userHandle))
                .name(email)
                .displayName(name)
                .build();
    }
}
