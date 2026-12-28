-- User Accounts with their Invitations, the Security Audit Log, and the Activity tables these reference.
-- Every table follows docs/entity_model.md; times are stored with their time zone.

CREATE SEQUENCE user_account_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE user_account
(
    id                        BIGINT DEFAULT nextval('user_account_seq') PRIMARY KEY,
    email                     VARCHAR(254),
    name                      VARCHAR(100),
    status                    VARCHAR(20) NOT NULL,
    platform_host             BOOLEAN     NOT NULL,
    completed_at              TIMESTAMP WITH TIME ZONE,
    disabled_reason           VARCHAR(500),
    disabled_at               TIMESTAMP WITH TIME ZONE,
    failed_sign_in_count      INTEGER     NOT NULL,
    sign_in_blocked_until     TIMESTAMP WITH TIME ZONE,
    last_selected_activity_id BIGINT,
    last_sign_in_at           TIMESTAMP WITH TIME ZONE,
    created_at                TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at                TIMESTAMP WITH TIME ZONE,
    CONSTRAINT user_account_status_ck CHECK (status IN ('Invited', 'Active', 'Disabled', 'Deleted')),
    CONSTRAINT user_account_email_ck CHECK (email ~ '^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$'),
    CONSTRAINT user_account_email_name_ck CHECK (
        (status = 'Deleted' AND email IS NULL AND name IS NULL)
            OR (status <> 'Deleted' AND email IS NOT NULL AND name IS NOT NULL)),
    CONSTRAINT user_account_completed_at_ck CHECK (
        (status <> 'Active' OR completed_at IS NOT NULL)
            AND (status <> 'Invited' OR completed_at IS NULL)),
    CONSTRAINT user_account_disabled_ck CHECK (
        (status = 'Disabled') = (disabled_reason IS NOT NULL AND disabled_at IS NOT NULL)
            AND (disabled_reason IS NULL) = (disabled_at IS NULL)),
    CONSTRAINT user_account_deleted_at_ck CHECK ((status = 'Deleted') = (deleted_at IS NOT NULL)),
    -- UC-013 BR-005: A disabled or deleted User Account holds no Platform Host role.
    CONSTRAINT user_account_platform_host_ck CHECK (NOT platform_host OR status IN ('Invited', 'Active')),
    CONSTRAINT user_account_failed_sign_in_count_ck CHECK (failed_sign_in_count >= 0)
);

-- UC-009 BR-001: An email address belongs to at most one User Account, ignoring case.
CREATE UNIQUE INDEX user_account_email_uk ON user_account (lower(email));

CREATE SEQUENCE activity_registration_request_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE activity_registration_request
(
    id                       BIGINT DEFAULT nextval('activity_registration_request_seq') PRIMARY KEY,
    activity_name            VARCHAR(100) NOT NULL,
    planned_start_date       DATE         NOT NULL,
    planned_end_date         DATE         NOT NULL,
    location                 VARCHAR(200) NOT NULL,
    proposed_supervisor_name VARCHAR(100) NOT NULL,
    contact_email            VARCHAR(254) NOT NULL,
    source                   VARCHAR(20)  NOT NULL,
    requester_id             BIGINT REFERENCES user_account (id),
    status                   VARCHAR(20)  NOT NULL,
    confirmation_token_hash  VARCHAR(128),
    confirmation_sent_at     TIMESTAMP WITH TIME ZONE,
    confirmed_at             TIMESTAMP WITH TIME ZONE,
    submitted_at             TIMESTAMP WITH TIME ZONE NOT NULL,
    decided_at               TIMESTAMP WITH TIME ZONE,
    decided_by_id            BIGINT REFERENCES user_account (id),
    decision_explanation     VARCHAR(1000),
    CONSTRAINT activity_registration_request_contact_email_ck
        CHECK (contact_email ~ '^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$'),
    CONSTRAINT activity_registration_request_source_ck CHECK (source IN ('Public', 'Application')),
    CONSTRAINT activity_registration_request_status_ck
        CHECK (status IN ('Unconfirmed', 'Pending', 'Approved', 'Rejected')),
    -- UC-001 BR-002: The planned end date is on or after the planned start date.
    CONSTRAINT activity_registration_request_planned_dates_ck CHECK (planned_end_date >= planned_start_date),
    CONSTRAINT activity_registration_request_confirmation_token_hash_uk UNIQUE (confirmation_token_hash),
    CONSTRAINT activity_registration_request_decision_ck CHECK (
        (status IN ('Approved', 'Rejected'))
            = (decided_at IS NOT NULL AND decided_by_id IS NOT NULL AND decision_explanation IS NOT NULL)
            AND (decided_at IS NULL) = (decided_by_id IS NULL)
            AND (decided_at IS NULL) = (decision_explanation IS NULL))
);

CREATE SEQUENCE activity_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE activity
(
    id                           BIGINT DEFAULT nextval('activity_seq') PRIMARY KEY,
    registration_request_id      BIGINT REFERENCES activity_registration_request (id),
    name                         VARCHAR(100) NOT NULL,
    location                     VARCHAR(200) NOT NULL,
    planned_start_date           DATE         NOT NULL,
    planned_end_date             DATE         NOT NULL,
    time_zone                    VARCHAR(50)  NOT NULL,
    status                       VARCHAR(20)  NOT NULL,
    bar_session_duration_minutes INTEGER      NOT NULL,
    multiple_units_allowed       BOOLEAN      NOT NULL,
    end_of_activity_policy       VARCHAR(30)  NOT NULL,
    stopped_at                   TIMESTAMP WITH TIME ZONE,
    stopped_by_id                BIGINT REFERENCES user_account (id),
    stopped_automatically        BOOLEAN      NOT NULL,
    anonymisation_date           DATE,
    extensions_used              INTEGER      NOT NULL,
    anonymised_at                TIMESTAMP WITH TIME ZONE,
    created_at                   TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT activity_registration_request_id_uk UNIQUE (registration_request_id),
    CONSTRAINT activity_status_ck
        CHECK (status IN ('Preparation', 'Active', 'Completed', 'Cancelled', 'Interrupted', 'Anonymised')),
    CONSTRAINT activity_end_of_activity_policy_ck CHECK (end_of_activity_policy IN ('Refund', 'Encourage Spending')),
    CONSTRAINT activity_planned_dates_ck CHECK (planned_end_date >= planned_start_date),
    CONSTRAINT activity_bar_session_duration_minutes_ck CHECK (bar_session_duration_minutes > 0),
    -- UC-038 BR-001: An Activity has at most 2 Extensions.
    CONSTRAINT activity_extensions_used_ck CHECK (extensions_used BETWEEN 0 AND 2),
    CONSTRAINT activity_stopped_at_ck CHECK (
        (status NOT IN ('Cancelled', 'Interrupted') OR stopped_at IS NOT NULL)
            AND (status NOT IN ('Preparation', 'Active', 'Completed') OR stopped_at IS NULL)),
    CONSTRAINT activity_stopped_by_id_ck CHECK (stopped_at IS NULL OR stopped_by_id IS NOT NULL
        OR stopped_automatically),
    CONSTRAINT activity_stopped_automatically_ck CHECK (NOT stopped_automatically
        OR (stopped_at IS NOT NULL AND stopped_by_id IS NULL)),
    CONSTRAINT activity_anonymisation_date_ck CHECK (status <> 'Preparation' OR anonymisation_date IS NULL),
    CONSTRAINT activity_anonymised_at_ck CHECK ((status = 'Anonymised') = (anonymised_at IS NOT NULL))
);

ALTER TABLE user_account
    ADD CONSTRAINT user_account_last_selected_activity_id_fk
        FOREIGN KEY (last_selected_activity_id) REFERENCES activity (id);

CREATE SEQUENCE invitation_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE invitation
(
    id              BIGINT DEFAULT nextval('invitation_seq') PRIMARY KEY,
    user_account_id BIGINT                   NOT NULL REFERENCES user_account (id),
    token_hash      VARCHAR(128)             NOT NULL,
    sent_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    used_at         TIMESTAMP WITH TIME ZONE,
    invalidated_at  TIMESTAMP WITH TIME ZONE,
    CONSTRAINT invitation_token_hash_uk UNIQUE (token_hash),
    CONSTRAINT invitation_expires_at_ck CHECK (expires_at = sent_at + INTERVAL '14 days'),
    CONSTRAINT invitation_used_at_ck CHECK (used_at IS NULL OR invalidated_at IS NULL)
);

-- UC-043 BR-002: A new Invitation makes every earlier one of the User Account invalid.
CREATE UNIQUE INDEX invitation_user_account_id_uk ON invitation (user_account_id)
    WHERE used_at IS NULL AND invalidated_at IS NULL;

CREATE SEQUENCE security_audit_log_entry_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE security_audit_log_entry
(
    id              BIGINT DEFAULT nextval('security_audit_log_entry_seq') PRIMARY KEY,
    event_type      VARCHAR(30)              NOT NULL,
    user_account_id BIGINT REFERENCES user_account (id),
    actor_id        BIGINT REFERENCES user_account (id),
    activity_id     BIGINT REFERENCES activity (id),
    subject_email   VARCHAR(254),
    reason          VARCHAR(500),
    details         VARCHAR(500),
    occurred_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT security_audit_log_entry_event_type_ck CHECK (event_type IN (
        'Sign-in', 'Failed Sign-in', 'Account Created', 'Password Changed', 'Role Change',
        'Pending Assignment', 'Assignment Withdrawn', 'Account Disabled', 'Account Restored',
        'Account Deleted', 'Access Removed', 'Erasure')),
    CONSTRAINT security_audit_log_entry_subject_email_ck
        CHECK (subject_email ~ '^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$')
);
