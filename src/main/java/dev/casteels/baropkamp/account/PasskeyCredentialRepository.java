package dev.casteels.baropkamp.account;

import static dev.casteels.baropkamp.db.Tables.SIGN_IN_METHOD;
import static dev.casteels.baropkamp.db.Tables.USER_ACCOUNT;
import static org.jooq.impl.DSL.selectOne;

import dev.casteels.baropkamp.db.tables.SignInMethod;

import com.webauthn4j.converter.AttestationObjectConverter;
import com.webauthn4j.converter.util.ObjectConverter;
import com.webauthn4j.data.attestation.AttestationObject;
import com.webauthn4j.data.attestation.authenticator.AAGUID;
import com.webauthn4j.data.attestation.authenticator.AttestedCredentialData;
import com.webauthn4j.data.attestation.authenticator.AuthenticatorData;
import com.webauthn4j.data.attestation.authenticator.COSEKey;
import com.webauthn4j.data.attestation.statement.NoneAttestationStatement;
import com.webauthn4j.data.extension.authenticator.RegistrationExtensionAuthenticatorOutput;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.Records;
import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.CredentialRecord;
import org.springframework.security.web.webauthn.api.ImmutableCredentialRecord;
import org.springframework.security.web.webauthn.api.ImmutablePublicKeyCose;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialType;
import org.springframework.security.web.webauthn.management.UserCredentialRepository;
import org.springframework.stereotype.Repository;

/**
 * The Passkeys of User Accounts, as Spring Security's WebAuthn support reads and writes them (ADR-004): one
 * sign-in method of type Passkey each, with its public key as COSE key in base64url.
 */
@Repository
class PasskeyCredentialRepository implements UserCredentialRepository {

    static final String PASSKEY = "Passkey";

    private final DSLContext ctx;
    private final ObjectConverter objectConverter = new ObjectConverter();

    PasskeyCredentialRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /** The User Account a Passkey belongs to, with whether the Passkey is enabled; empty for an unknown one. */
    Optional<PasskeySignInMethod> findPasskey(Bytes credentialId) {
        return ctx.select(USER_ACCOUNT.ID, USER_ACCOUNT.NAME, USER_ACCOUNT.EMAIL, USER_ACCOUNT.STATUS,
                        SIGN_IN_METHOD.ENABLED)
                .from(SIGN_IN_METHOD)
                .join(USER_ACCOUNT).on(USER_ACCOUNT.ID.eq(SIGN_IN_METHOD.USER_ACCOUNT_ID))
                .where(SIGN_IN_METHOD.PASSKEY_CREDENTIAL_ID.eq(credentialId.toBase64UrlString()))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSKEY))
                .fetchOptional(record -> new PasskeySignInMethod(record.value1(), record.value2(), record.value3(),
                        UserAccountStatus.of(record.value4()), record.value5()));
    }

    /** The Passkeys of the User Account, oldest first (UC-048 step 2). */
    List<AccountPasskey> findPasskeys(long userAccountId) {
        return ctx.select(SIGN_IN_METHOD.PASSKEY_CREDENTIAL_ID, SIGN_IN_METHOD.PASSKEY_LABEL, SIGN_IN_METHOD.CREATED_AT,
                        SIGN_IN_METHOD.PASSKEY_LAST_USED_AT)
                .from(SIGN_IN_METHOD)
                .where(SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSKEY))
                .orderBy(SIGN_IN_METHOD.CREATED_AT, SIGN_IN_METHOD.ID)
                .fetch(Records.mapping(AccountPasskey::new));
    }

    /**
     * Removes a Passkey of the User Account (UC-048 A8).
     * @return false when it is not a Passkey of the User Account, or its last sign-in method
     */
    boolean deletePasskey(long userAccountId, String credentialId) {
        SignInMethod other = SIGN_IN_METHOD.as("other");
        return ctx.deleteFrom(SIGN_IN_METHOD)
                .where(SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSKEY))
                .and(SIGN_IN_METHOD.PASSKEY_CREDENTIAL_ID.eq(credentialId))
                // UC-048 BR-001: A Passkey is removed only while the User Account keeps another sign-in method.
                .andExists(selectOne().from(other).where(other.USER_ACCOUNT_ID.eq(userAccountId))
                        .and(other.ID.ne(SIGN_IN_METHOD.ID)))
                .execute() == 1;
    }

    /**
     * Stores the new name of a Passkey of the User Account (UC-048 A18).
     * @return false when it is not a Passkey of the User Account
     */
    boolean rename(long userAccountId, String credentialId, String label) {
        return ctx.update(SIGN_IN_METHOD)
                .set(SIGN_IN_METHOD.PASSKEY_LABEL, label)
                .where(SIGN_IN_METHOD.USER_ACCOUNT_ID.eq(userAccountId))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSKEY))
                .and(SIGN_IN_METHOD.PASSKEY_CREDENTIAL_ID.eq(credentialId))
                .execute() == 1;
    }

    /** The moment of the last sign-in with the Passkey (UC-011 step 6, UC-010 step 7). */
    void setLastUsed(String credentialId, OffsetDateTime usedAt) {
        ctx.update(SIGN_IN_METHOD)
                .set(SIGN_IN_METHOD.PASSKEY_LAST_USED_AT, usedAt)
                .where(SIGN_IN_METHOD.PASSKEY_CREDENTIAL_ID.eq(credentialId))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSKEY))
                .execute();
    }

    /** Whether the Passkey was synchronised between devices at the last sign-in. */
    void setBackedUp(Bytes credentialId, boolean backedUp) {
        ctx.update(SIGN_IN_METHOD)
                .set(SIGN_IN_METHOD.PASSKEY_BACKED_UP, backedUp)
                .where(SIGN_IN_METHOD.PASSKEY_CREDENTIAL_ID.eq(credentialId.toBase64UrlString()))
                .execute();
    }

    @Override
    public CredentialRecord findByCredentialId(Bytes credentialId) {
        return ctx.select(SIGN_IN_METHOD.asterisk(), USER_ACCOUNT.PASSKEY_USER_HANDLE)
                .from(SIGN_IN_METHOD)
                .join(USER_ACCOUNT).on(USER_ACCOUNT.ID.eq(SIGN_IN_METHOD.USER_ACCOUNT_ID))
                .where(SIGN_IN_METHOD.PASSKEY_CREDENTIAL_ID.eq(credentialId.toBase64UrlString()))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSKEY))
                .fetchOptional(this::credentialRecord)
                .orElse(null);
    }

    @Override
    public List<CredentialRecord> findByUserId(Bytes userId) {
        return ctx.select(SIGN_IN_METHOD.asterisk(), USER_ACCOUNT.PASSKEY_USER_HANDLE)
                .from(SIGN_IN_METHOD)
                .join(USER_ACCOUNT).on(USER_ACCOUNT.ID.eq(SIGN_IN_METHOD.USER_ACCOUNT_ID))
                .where(USER_ACCOUNT.PASSKEY_USER_HANDLE.eq(userId.toBase64UrlString()))
                .and(SIGN_IN_METHOD.METHOD_TYPE.eq(PASSKEY))
                .fetch(this::credentialRecord);
    }

    /**
     * Stores a registered Passkey (UC-010 step 5) as an enabled sign-in method of the User Account whose user
     * handle it carries, or the signature counter of a known one after a sign-in (UC-011 steps 3-4).
     */
    @Override
    public void save(CredentialRecord credential) {
        String credentialId = credential.getCredentialId().toBase64UrlString();
        int updated = ctx.update(SIGN_IN_METHOD)
                .set(SIGN_IN_METHOD.PASSKEY_SIGNATURE_COUNT, credential.getSignatureCount())
                .where(SIGN_IN_METHOD.PASSKEY_CREDENTIAL_ID.eq(credentialId))
                .execute();
        if (updated == 1) {
            return;
        }
        ctx.insertInto(SIGN_IN_METHOD)
                .set(SIGN_IN_METHOD.USER_ACCOUNT_ID, ctx.select(USER_ACCOUNT.ID).from(USER_ACCOUNT)
                        .where(USER_ACCOUNT.PASSKEY_USER_HANDLE.eq(credential.getUserEntityUserId()
                                .toBase64UrlString())))
                .set(SIGN_IN_METHOD.METHOD_TYPE, PASSKEY)
                .set(SIGN_IN_METHOD.CREDENTIAL, new Bytes(credential.getPublicKey().getBytes()).toBase64UrlString())
                .set(SIGN_IN_METHOD.PASSKEY_CREDENTIAL_ID, credentialId)
                .set(SIGN_IN_METHOD.PASSKEY_SIGNATURE_COUNT, credential.getSignatureCount())
                .set(SIGN_IN_METHOD.PASSKEY_BACKUP_ELIGIBLE, credential.isBackupEligible())
                .set(SIGN_IN_METHOD.PASSKEY_BACKED_UP, credential.isBackupState())
                .set(SIGN_IN_METHOD.PASSKEY_USER_VERIFIED, credential.isUvInitialized())
                // UC-048 BR-007: the name chosen when the Passkey is added
                .set(SIGN_IN_METHOD.PASSKEY_LABEL, credential.getLabel().isEmpty() ? null : credential.getLabel())
                .set(SIGN_IN_METHOD.ENABLED, true)
                .set(SIGN_IN_METHOD.CREATED_AT, credential.getCreated().atOffset(ZoneOffset.UTC))
                .execute();
    }

    @Override
    public void delete(Bytes credentialId) {
        ctx.deleteFrom(SIGN_IN_METHOD)
                .where(SIGN_IN_METHOD.PASSKEY_CREDENTIAL_ID.eq(credentialId.toBase64UrlString()))
                .execute();
    }

    private CredentialRecord credentialRecord(Record record) {
        Bytes credentialId = Bytes.fromBase64(record.get(SIGN_IN_METHOD.PASSKEY_CREDENTIAL_ID));
        byte[] publicKey = Bytes.fromBase64(record.get(SIGN_IN_METHOD.CREDENTIAL)).getBytes();
        boolean userVerified = record.get(SIGN_IN_METHOD.PASSKEY_USER_VERIFIED);
        boolean backupEligible = record.get(SIGN_IN_METHOD.PASSKEY_BACKUP_ELIGIBLE);
        boolean backedUp = record.get(SIGN_IN_METHOD.PASSKEY_BACKED_UP);
        long signatureCount = record.get(SIGN_IN_METHOD.PASSKEY_SIGNATURE_COUNT);
        String label = record.get(SIGN_IN_METHOD.PASSKEY_LABEL);
        return ImmutableCredentialRecord.builder()
                .credentialType(PublicKeyCredentialType.PUBLIC_KEY)
                .credentialId(credentialId)
                .userEntityUserId(Bytes.fromBase64(record.get(USER_ACCOUNT.PASSKEY_USER_HANDLE)))
                .publicKey(new ImmutablePublicKeyCose(publicKey))
                .signatureCount(signatureCount)
                .uvInitialized(userVerified)
                .transports(Set.of())
                .backupEligible(backupEligible)
                .backupState(backedUp)
                .attestationObject(attestationObject(credentialId, publicKey, signatureCount, userVerified,
                        backupEligible, backedUp))
                .created(record.get(SIGN_IN_METHOD.CREATED_AT).toInstant())
                .lastUsed(record.get(SIGN_IN_METHOD.CREATED_AT).toInstant())
                .label(label == null ? "" : label)
                .build();
    }

    // Spring Security verifies a sign-in against the attestation object of the registration; only the public key
    // and the flags are kept (entity model), so an attestation object of format "none" is built from them.
    private Bytes attestationObject(Bytes credentialId, byte[] publicKey, long signatureCount, boolean userVerified,
            boolean backupEligible, boolean backedUp) {
        COSEKey coseKey = objectConverter.getCborConverter().readValue(publicKey, COSEKey.class);
        byte flags = (byte) (AuthenticatorData.BIT_UP | AuthenticatorData.BIT_AT
                | (userVerified ? AuthenticatorData.BIT_UV : 0)
                | (backupEligible ? AuthenticatorData.BIT_BE : 0)
                | (backedUp ? AuthenticatorData.BIT_BS : 0));
        AuthenticatorData<RegistrationExtensionAuthenticatorOutput> data = new AuthenticatorData<>(new byte[32], flags, signatureCount,
                        new AttestedCredentialData(AAGUID.ZERO, credentialId.getBytes(), coseKey));
        return new Bytes(new AttestationObjectConverter(objectConverter)
                .convertToBytes(new AttestationObject(data, new NoneAttestationStatement())));
    }
}
