-- Sign-in methods, known devices, the password sign-in failures and blocks, Activity roles, Pending
-- Assignments and notifications, as docs/entity_model.md defines them. The failure count moves from
-- user_account to password_sign_in_failure, which counts per email address (UC-011 BR-002).

ALTER TABLE user_account
    DROP CONSTRAINT user_account_failed_sign_in_count_ck,
    DROP COLUMN failed_sign_in_count,
    DROP COLUMN sign_in_blocked_until;

CREATE SEQUENCE sign_in_method_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE sign_in_method
(
    id                       BIGINT DEFAULT nextval('sign_in_method_seq') PRIMARY KEY,
    user_account_id          BIGINT                   NOT NULL REFERENCES user_account (id),
    method_type              VARCHAR(20)              NOT NULL,
    provider_name            VARCHAR(50),
    external_subject         VARCHAR(255),
    credential               VARCHAR(500),
    second_factor_credential VARCHAR(500),
    enabled                  BOOLEAN                  NOT NULL,
    created_at               TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT sign_in_method_method_type_ck CHECK (method_type IN ('Identity Provider', 'Passkey', 'Password')),
    CONSTRAINT sign_in_method_identity_provider_ck CHECK (method_type <> 'Identity Provider'
        OR (provider_name IS NOT NULL AND external_subject IS NOT NULL)),
    CONSTRAINT sign_in_method_passkey_ck CHECK (method_type <> 'Passkey' OR credential IS NOT NULL),
    -- UC-011 BR-001: A password always comes with a second factor.
    CONSTRAINT sign_in_method_password_ck CHECK (method_type <> 'Password'
        OR (credential IS NOT NULL AND second_factor_credential IS NOT NULL)),
    CONSTRAINT sign_in_method_provider_subject_uk UNIQUE (provider_name, external_subject)
);

CREATE SEQUENCE known_device_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE known_device
(
    id                 BIGINT DEFAULT nextval('known_device_seq') PRIMARY KEY,
    user_account_id    BIGINT                   NOT NULL REFERENCES user_account (id),
    device_fingerprint VARCHAR(255)             NOT NULL,
    first_seen_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    last_seen_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    device_description VARCHAR(100)             NOT NULL,
    -- UC-011 BR-006: One browser identifier is known separately per User Account.
    CONSTRAINT known_device_user_account_id_device_fingerprint_uk UNIQUE (user_account_id, device_fingerprint),
    CONSTRAINT known_device_last_seen_at_ck CHECK (last_seen_at >= first_seen_at)
);

CREATE SEQUENCE password_sign_in_failure_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE password_sign_in_failure
(
    id            BIGINT DEFAULT nextval('password_sign_in_failure_seq') PRIMARY KEY,
    email_address VARCHAR(254)             NOT NULL,
    failed_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    -- UC-011 BR-002: Failures count per email address entered, in lower case.
    CONSTRAINT password_sign_in_failure_email_address_ck CHECK (email_address = lower(email_address)
        AND email_address ~ '^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$')
);

CREATE INDEX password_sign_in_failure_email_address_ix ON password_sign_in_failure (email_address, failed_at);

CREATE SEQUENCE password_sign_in_block_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE password_sign_in_block
(
    id            BIGINT DEFAULT nextval('password_sign_in_block_seq') PRIMARY KEY,
    email_address VARCHAR(254)             NOT NULL,
    blocked_until TIMESTAMP WITH TIME ZONE NOT NULL,
    -- UC-011 BR-002: An email address has at most one block.
    CONSTRAINT password_sign_in_block_email_address_uk UNIQUE (email_address),
    CONSTRAINT password_sign_in_block_email_address_ck CHECK (email_address = lower(email_address)
        AND email_address ~ '^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$')
);

CREATE SEQUENCE activity_role_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE activity_role
(
    id              BIGINT DEFAULT nextval('activity_role_seq') PRIMARY KEY,
    activity_id     BIGINT                   NOT NULL REFERENCES activity (id),
    user_account_id BIGINT                   NOT NULL REFERENCES user_account (id),
    role            VARCHAR(30)              NOT NULL,
    granted_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    granted_by_id   BIGINT REFERENCES user_account (id),
    CONSTRAINT activity_role_role_ck CHECK (role IN ('Primary Supervisor', 'Assistant Supervisor', 'Member')),
    CONSTRAINT activity_role_activity_id_user_account_id_uk UNIQUE (activity_id, user_account_id)
);

-- UC-004 BR-003: An Activity has at most one Primary Supervisor.
CREATE UNIQUE INDEX activity_role_primary_supervisor_uk ON activity_role (activity_id)
    WHERE role = 'Primary Supervisor';

CREATE SEQUENCE pending_assignment_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE pending_assignment
(
    id                          BIGINT DEFAULT nextval('pending_assignment_seq') PRIMARY KEY,
    activity_id                 BIGINT                   NOT NULL REFERENCES activity (id),
    email                       VARCHAR(254)             NOT NULL,
    role                        VARCHAR(30)              NOT NULL,
    former_primary_keeps_member BOOLEAN,
    created_at                  TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by_id               BIGINT                   NOT NULL REFERENCES user_account (id),
    CONSTRAINT pending_assignment_role_ck CHECK (role IN ('Primary Supervisor', 'Member')),
    CONSTRAINT pending_assignment_email_ck CHECK (email ~ '^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$'),
    CONSTRAINT pending_assignment_former_primary_keeps_member_ck
        CHECK (former_primary_keeps_member IS NULL OR role = 'Primary Supervisor')
);

CREATE UNIQUE INDEX pending_assignment_activity_id_email_uk ON pending_assignment (activity_id, lower(email));

CREATE SEQUENCE notification_seq START WITH 1 INCREMENT BY 1 CACHE 50;

-- One value per event shared by every copy sent to several recipients (UC-040 BR-008).
CREATE SEQUENCE notification_group_seq START WITH 1 INCREMENT BY 1;

-- approval_request_id gets its foreign key in the migration that creates approval_request.
CREATE TABLE notification
(
    id                  BIGINT DEFAULT nextval('notification_seq') PRIMARY KEY,
    recipient_id        BIGINT                   NOT NULL REFERENCES user_account (id),
    activity_id         BIGINT REFERENCES activity (id),
    approval_request_id BIGINT,
    notification_type   VARCHAR(50)              NOT NULL,
    message             VARCHAR(500)             NOT NULL,
    action_required     BOOLEAN                  NOT NULL,
    platform_level      BOOLEAN                  NOT NULL,
    notification_group  BIGINT                   NOT NULL,
    outcome             VARCHAR(30),
    deadline            TIMESTAMP WITH TIME ZONE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    email_sent_at       TIMESTAMP WITH TIME ZONE,
    read_at             TIMESTAMP WITH TIME ZONE,
    handled_at          TIMESTAMP WITH TIME ZONE,
    declined            BOOLEAN                  NOT NULL,
    hidden_at           TIMESTAMP WITH TIME ZONE,
    CONSTRAINT notification_outcome_ck CHECK (outcome IN ('Completed Elsewhere', 'Not Applicable')),
    CONSTRAINT notification_outcome_handled_at_ck CHECK (outcome IS NULL OR handled_at IS NOT NULL),
    CONSTRAINT notification_declined_ck CHECK (NOT declined OR handled_at IS NOT NULL)
);

CREATE INDEX notification_recipient_id_ix ON notification (recipient_id);
