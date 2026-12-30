-- The Recovery Codes of a Second Factor (UC-046 BR-004, UC-011 BR-011), the moment a Passkey was last used and its
-- name of at most 50 characters (UC-048 step 2, BR-007), and the event types of the Security Audit Log for them and
-- for the reset of a Second Factor (UC-011 A14, UC-048 A17, UC-051; NFR-021).

CREATE SEQUENCE recovery_code_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE recovery_code
(
    id                BIGINT DEFAULT nextval('recovery_code_seq') PRIMARY KEY,
    sign_in_method_id BIGINT                   NOT NULL REFERENCES sign_in_method (id) ON DELETE CASCADE,
    -- UC-046 BR-004: a Recovery Code is stored only as a one-way hash, never in a readable form
    code_hash         VARCHAR(128)             NOT NULL,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    used_at           TIMESTAMP WITH TIME ZONE,
    CONSTRAINT recovery_code_code_hash_uk UNIQUE (sign_in_method_id, code_hash)
);

-- A Passkey named before UC-048 BR-007 keeps its name, trimmed and cut to 50 characters; an empty one has no name.
UPDATE sign_in_method
SET passkey_label = NULLIF(btrim(left(btrim(passkey_label), 50)), '')
WHERE passkey_label IS NOT NULL
  AND (length(passkey_label) > 50 OR passkey_label <> btrim(passkey_label) OR btrim(passkey_label) = '');

ALTER TABLE sign_in_method
    ALTER COLUMN passkey_label TYPE VARCHAR(50),
    ADD COLUMN passkey_last_used_at TIMESTAMP WITH TIME ZONE,
    -- UC-048 BR-007: The name of a Passkey has 1 to 50 characters, without spaces at the start or end.
    ADD CONSTRAINT sign_in_method_passkey_label_ck CHECK (passkey_label IS NULL
        OR (length(passkey_label) BETWEEN 1 AND 50 AND passkey_label = btrim(passkey_label))),
    ADD CONSTRAINT sign_in_method_passkey_last_used_at_ck CHECK (method_type = 'Passkey'
        OR passkey_last_used_at IS NULL);

-- The event types of the entity model, with those of the Recovery Codes and the reset.
ALTER TABLE security_audit_log_entry DROP CONSTRAINT security_audit_log_entry_event_type_ck;
ALTER TABLE security_audit_log_entry
    ADD CONSTRAINT security_audit_log_entry_event_type_ck CHECK (event_type IN (
        'Sign-in', 'Failed Sign-in', 'Account Created', 'Password Changed', 'Role Change',
        'Pending Assignment', 'Assignment Withdrawn', 'Account Disabled', 'Account Restored',
        'Account Deleted', 'Access Removed', 'Erasure', 'Platform Bootstrap Completed', 'Second Factor Set Up',
        'Second Factor Removed', 'Sign-in Method Added', 'Sign-in Method Removed', 'Email Changed',
        'Recovery Code Used', 'Recovery Codes Replaced', 'Second Factor Reset'));
