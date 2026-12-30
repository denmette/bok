-- The confirmation link of a new email address (UC-048 A10, BR-005), and the event types of the Security Audit Log
-- that changes of the own sign-in methods and email address record (UC-048, NFR-021).

CREATE SEQUENCE email_change_request_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE email_change_request
(
    id              BIGINT DEFAULT nextval('email_change_request_seq') PRIMARY KEY,
    user_account_id BIGINT                   NOT NULL REFERENCES user_account (id),
    new_email       VARCHAR(254)             NOT NULL,
    token_hash      VARCHAR(128)             NOT NULL,
    requested_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    used_at         TIMESTAMP WITH TIME ZONE,
    CONSTRAINT email_change_request_new_email_ck CHECK (new_email ~ '^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$'),
    CONSTRAINT email_change_request_token_hash_uk UNIQUE (token_hash),
    -- UC-048 BR-005: The link is valid only before the moment exactly 24 hours after its email was handed over.
    CONSTRAINT email_change_request_expires_at_ck CHECK (expires_at = requested_at + INTERVAL '24 hours')
);

-- UC-048 BR-005: A User Account has at most one open request; a new one removes the earlier one.
CREATE UNIQUE INDEX email_change_request_user_account_id_uk ON email_change_request (user_account_id)
    WHERE used_at IS NULL;

-- The event types of the entity model, with those of UC-048.
ALTER TABLE security_audit_log_entry DROP CONSTRAINT security_audit_log_entry_event_type_ck;
ALTER TABLE security_audit_log_entry
    ADD CONSTRAINT security_audit_log_entry_event_type_ck CHECK (event_type IN (
        'Sign-in', 'Failed Sign-in', 'Account Created', 'Password Changed', 'Role Change',
        'Pending Assignment', 'Assignment Withdrawn', 'Account Disabled', 'Account Restored',
        'Account Deleted', 'Access Removed', 'Erasure', 'Platform Bootstrap Completed', 'Second Factor Set Up',
        'Second Factor Removed', 'Sign-in Method Added', 'Sign-in Method Removed', 'Email Changed'));
