-- What a Passkey needs (UC-010 A1, UC-011 A1): the random user handle of the User Account, and the identifier,
-- signature counter, flags and label of each Passkey.

ALTER TABLE user_account
    ADD COLUMN passkey_user_handle VARCHAR(100),
    ADD CONSTRAINT user_account_passkey_user_handle_uk UNIQUE (passkey_user_handle),
    ADD CONSTRAINT user_account_passkey_user_handle_ck CHECK (status <> 'Deleted' OR passkey_user_handle IS NULL);

ALTER TABLE sign_in_method
    ADD COLUMN passkey_credential_id   VARCHAR(1400),
    ADD COLUMN passkey_signature_count BIGINT,
    ADD COLUMN passkey_backup_eligible BOOLEAN,
    ADD COLUMN passkey_backed_up       BOOLEAN,
    ADD COLUMN passkey_user_verified   BOOLEAN,
    ADD COLUMN passkey_label           VARCHAR(100),
    ADD CONSTRAINT sign_in_method_passkey_credential_id_uk UNIQUE (passkey_credential_id);

ALTER TABLE sign_in_method DROP CONSTRAINT sign_in_method_passkey_ck;
ALTER TABLE sign_in_method
    ADD CONSTRAINT sign_in_method_passkey_ck CHECK (method_type <> 'Passkey'
        OR (credential IS NOT NULL AND passkey_credential_id IS NOT NULL AND passkey_signature_count IS NOT NULL
            AND passkey_backup_eligible IS NOT NULL AND passkey_backed_up IS NOT NULL
            AND passkey_user_verified IS NOT NULL));
