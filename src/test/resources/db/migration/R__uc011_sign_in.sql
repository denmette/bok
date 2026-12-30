-- Test data of UC-011 Sign In and UC-046 Set Up Second Factor: Staff Users with a password, most with a Second
-- Factor, their Activities and roles, and Pending Assignments. The password of every test User Account is
-- Kampvuur-2027!, a test value; the secret of the Second Factor is GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ, stored
-- encrypted (C-024) with the test key of src/test/resources/config/application.properties. Fixed ids from
-- 900100; safe to run again.

INSERT INTO activity (id, public_id, name, location, planned_start_date, planned_end_date, time_zone, status,
                      bar_session_duration_minutes, multiple_units_allowed, end_of_activity_policy,
                      stopped_automatically, extensions_used, anonymised_at, created_at)
VALUES (900201, '00000000-0000-4000-8000-000000900201', 'Zomerkamp 2027', 'Kampterrein De Heide', DATE '2027-07-10', DATE '2027-07-20', 'Europe/Brussels',
        'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900202, '00000000-0000-4000-8000-000000900202', 'Winterkamp 2027', 'Jeugdherberg Het Woud', DATE '2027-12-27', DATE '2027-12-30', 'Europe/Brussels',
        'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900203, '00000000-0000-4000-8000-000000900203', 'Voorjaarskamp 2025', 'Kampterrein De Heide', DATE '2025-04-01', DATE '2025-04-05', 'Europe/Brussels',
        'Anonymised', 60, FALSE, 'Refund', FALSE, 0, TIMESTAMP WITH TIME ZONE '2026-01-10 10:00:00+01',
        TIMESTAMP WITH TIME ZONE '2025-01-01 10:00:00+01'),
       (900204, '00000000-0000-4000-8000-000000900204', 'Paaskamp 2027', 'Kampterrein De Heide', DATE '2027-03-29', DATE '2027-04-02', 'Europe/Brussels',
        'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, disabled_reason, disabled_at,
                          last_selected_activity_id, created_at)
VALUES (900101, '00000000-0000-4000-8000-000000900101', 'sam.staff@example.test', 'Sam Staff', 'Active', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
        NULL, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900102, '00000000-0000-4000-8000-000000900102', 'lena.leider@example.test', 'Lena Leider', 'Active', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
        NULL, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900103, '00000000-0000-4000-8000-000000900103', 'dora.disabled@example.test', 'Dora Disabled', 'Disabled', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
        'Test data: left the platform', TIMESTAMP WITH TIME ZONE '2026-04-01 10:00:00+01', NULL,
        TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900104, '00000000-0000-4000-8000-000000900104', 'nina.nieuw@example.test', 'Nina Nieuw', 'Active', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
        NULL, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900105, '00000000-0000-4000-8000-000000900105', 'pim.pending@example.test', 'Pim Pending', 'Active', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
        NULL, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900106, '00000000-0000-4000-8000-000000900106', 'lars.laatst@example.test', 'Lars Laatst', 'Active', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
        NULL, NULL, 900202, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900107, '00000000-0000-4000-8000-000000900107', 'pieter.primair@example.test', 'Pieter Primair', 'Active', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
        NULL, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900108, '00000000-0000-4000-8000-000000900108', 'bo.baas@example.test', 'Bo Baas', 'Active', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
        NULL, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900109, '00000000-0000-4000-8000-000000900109', 'ilona.invited@example.test', 'Ilona Invited', 'Invited', FALSE, NULL,
        NULL, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
SELECT account.id, account.id, 'Password',
       '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg',
       'v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley', account.status = 'Active',
       TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01'
FROM user_account account
WHERE account.id IN (900001, 900101, 900102, 900103, 900104, 900105, 900106, 900107, 900108)
-- a database from before C-024 holds the secret unencrypted: replace it
ON CONFLICT (id) DO UPDATE SET second_factor_credential = EXCLUDED.second_factor_credential;

INSERT INTO activity_role (id, activity_id, user_account_id, role, granted_at)
VALUES (900301, 900201, 900101, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (900302, 900201, 900102, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (900303, 900202, 900102, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (900304, 900203, 900104, 'Member', TIMESTAMP WITH TIME ZONE '2025-03-03 10:00:00+01'),
       (900305, 900201, 900106, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (900306, 900202, 900106, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (900307, 900204, 900107, 'Primary Supervisor', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO pending_assignment (id, activity_id, email, role, former_primary_keeps_member, created_at, created_by_id)
VALUES (900401, 900202, 'Pim.Pending@example.test', 'Member', NULL, TIMESTAMP WITH TIME ZONE '2026-03-04 10:00:00+01',
        900102),
       (900402, 900204, 'bo.baas@example.test', 'Primary Supervisor', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-04 10:00:00+01', 900001)
ON CONFLICT DO NOTHING;

-- A replacement of a Primary Supervisor who loses all access, and an Activity whose open notification group says
-- that it has no Primary Supervisor.
INSERT INTO activity (id, public_id, name, location, planned_start_date, planned_end_date, time_zone, status,
                      bar_session_duration_minutes, multiple_units_allowed, end_of_activity_policy,
                      stopped_automatically, extensions_used, anonymised_at, created_at)
VALUES (900205, '00000000-0000-4000-8000-000000900205', 'Herfstkamp 2027', 'Kampterrein De Heide', DATE '2027-10-25', DATE '2027-10-29', 'Europe/Brussels',
        'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900206, '00000000-0000-4000-8000-000000900206', 'Kerstkamp 2027', 'Jeugdherberg Het Woud', DATE '2027-12-22', DATE '2027-12-24', 'Europe/Brussels',
        'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, created_at)
VALUES (900110, '00000000-0000-4000-8000-000000900110', 'hanne.herfst@example.test', 'Hanne Herfst', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900111, '00000000-0000-4000-8000-000000900111', 'karel.kerst@example.test', 'Karel Kerst', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900112, '00000000-0000-4000-8000-000000900112', 'kim.kerst@example.test', 'Kim Kerst', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
SELECT account.id, account.id, 'Password',
       '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg',
       'v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley', TRUE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01'
FROM user_account account
WHERE account.id IN (900110, 900111, 900112)
-- a database from before C-024 holds the secret unencrypted: replace it
ON CONFLICT (id) DO UPDATE SET second_factor_credential = EXCLUDED.second_factor_credential;

INSERT INTO activity_role (id, activity_id, user_account_id, role, granted_at)
VALUES (900308, 900206, 900111, 'Primary Supervisor', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO pending_assignment (id, activity_id, email, role, former_primary_keeps_member, created_at, created_by_id)
VALUES (900403, 900205, 'hanne.herfst@example.test', 'Primary Supervisor', NULL,
        TIMESTAMP WITH TIME ZONE '2026-03-04 10:00:00+01', 900001),
       (900404, 900206, 'kim.kerst@example.test', 'Primary Supervisor', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-04 10:00:00+01', 900001)
ON CONFLICT DO NOTHING;

INSERT INTO notification (id, recipient_id, activity_id, notification_type, message, action_required, platform_level,
                          notification_group, created_at, declined)
VALUES (900501, 900001, 900205, 'No Primary Supervisor', 'Herfstkamp 2027 heeft geen hoofdverantwoordelijke.', TRUE,
        TRUE, 900501, TIMESTAMP WITH TIME ZONE '2026-03-05 10:00:00+01', FALSE),
       (900502, 900111, 900206, 'Activity Update', 'Test data: a notification of Kerstkamp 2027.', FALSE, FALSE,
        900502, TIMESTAMP WITH TIME ZONE '2026-03-05 10:00:00+01', FALSE)
ON CONFLICT DO NOTHING;

-- UC-011 BR-005: twenty addresses of each kind for the answer time: active User Accounts with a password
-- (900601-900620 and, to start a block, 900641-900660) and User Accounts that are not active (900621-900640).
INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, disabled_reason, disabled_at, created_at)
SELECT n, ('00000000-0000-4000-8000-' || lpad(n::text, 12, '0'))::uuid,
       CASE WHEN n <= 900620 THEN 'tijd.actief.' WHEN n <= 900640 THEN 'tijd.uit.' ELSE 'tijd.blok.' END
           || (n - 900600) || '@example.test',
       'Tijd ' || (n - 900600), CASE WHEN n BETWEEN 900621 AND 900640 THEN 'Disabled' ELSE 'Active' END, FALSE,
       TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
       CASE WHEN n BETWEEN 900621 AND 900640 THEN 'Test data: not active' END,
       CASE WHEN n BETWEEN 900621 AND 900640 THEN TIMESTAMP WITH TIME ZONE '2026-04-01 10:00:00+01' END,
       TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'
FROM generate_series(900601, 900660) AS n
ON CONFLICT DO NOTHING;

INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
SELECT account.id, account.id, 'Password',
       '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg',
       'v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley', account.status = 'Active', TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01'
FROM user_account account
WHERE account.id BETWEEN 900601 AND 900660
-- a database from before C-024 holds the secret unencrypted: replace it
ON CONFLICT (id) DO UPDATE SET second_factor_credential = EXCLUDED.second_factor_credential;

-- Staff Users with a password but no Second Factor (UC-011 A12, BR-009; UC-046): one with an Activity, one without
-- any, and one with two Activities and none selected last.
INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, created_at)
VALUES (900120, '00000000-0000-4000-8000-000000900120', 'wim.wachtwoord@example.test', 'Wim Wachtwoord', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900121, '00000000-0000-4000-8000-000000900121', 'wanda.wachtwoord@example.test', 'Wanda Wachtwoord', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900122, '00000000-0000-4000-8000-000000900122', 'willem.wachtwoord@example.test', 'Willem Wachtwoord', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
SELECT account.id, account.id, 'Password',
       '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg',
       NULL, TRUE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01'
FROM user_account account
WHERE account.id IN (900120, 900121, 900122)
ON CONFLICT DO NOTHING;

INSERT INTO activity_role (id, activity_id, user_account_id, role, granted_at)
VALUES (900320, 900201, 900120, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (900322, 900201, 900122, 'Assistant Supervisor', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (900323, 900202, 900122, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01')
ON CONFLICT DO NOTHING;

-- A Platform Host who also has a role in two Activities, none selected last (UC-016 BR-002, NFR-015)
INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, created_at)
VALUES (900130, '00000000-0000-4000-8000-000000900130', 'hugo.host@example.test', 'Hugo Host', 'Active', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
VALUES (900130, 900130, 'Password',
        '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg',
        'v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO activity_role (id, activity_id, user_account_id, role, granted_at)
VALUES (900330, 900201, 900130, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (900331, 900202, 900130, 'Assistant Supervisor', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01')
ON CONFLICT DO NOTHING;

-- UC-011 BR-004: a Staff User whose Activity selected last is Anonymised, with a role in one other Activity
INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, last_selected_activity_id, created_at)
VALUES (900131, '00000000-0000-4000-8000-000000900131', 'anouk.anoniem@example.test', 'Anouk Anoniem', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', 900203, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
VALUES (900131, 900131, 'Password',
        '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg',
        'v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO activity_role (id, activity_id, user_account_id, role, granted_at)
VALUES (900332, 900203, 900131, 'Member', TIMESTAMP WITH TIME ZONE '2025-03-03 10:00:00+01'),
       (900333, 900201, 900131, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01')
ON CONFLICT DO NOTHING;

-- UC-011 A3: an active User Account without a password sign-in method
INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, created_at)
VALUES (900132, '00000000-0000-4000-8000-000000900132', 'iris.idp@example.test', 'Iris Idp', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO sign_in_method (id, user_account_id, method_type, provider_name, external_subject, enabled, created_at)
VALUES (900132, 900132, 'Identity Provider', 'Google', 'test-subject-iris', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01')
ON CONFLICT DO NOTHING;

-- UC-011 steps 3-4: an active User Account with a Passkey, and a password without Second Factor for its failed sign-ins
-- (BR-002) and the message of BR-009; the private keys of both Passkeys are in SignInSteps, for the test device
INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, passkey_user_handle, created_at)
VALUES (900140, '00000000-0000-4000-8000-000000900140', 'pia.passkey@example.test', 'Pia Passkey', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
        'wiPmllCdBv8evnvoA214TdTAMHhs2IJmKs3Fcy33pKp-g8x7cua8zMI_d4N-t1aEAI45l8XaFq7NaJ5vrANscg',
        TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential,
                            passkey_credential_id, passkey_signature_count, passkey_backup_eligible, passkey_backed_up,
                            passkey_user_verified, passkey_label, enabled, created_at)
VALUES (900140, 900140, 'Password',
        '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg', NULL,
        NULL, NULL, NULL, NULL, NULL, NULL, TRUE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01'),
       (900141, 900140, 'Passkey',
        'pQECAyYgASFYINd1CvrkFtfO7SZURPQkP9beWvfge_GDryR704qVk3voIlggCZp-WImJOndPvIAQLA6kEtpy0CGY5ONOVwQ-ac_WXpA', NULL,
        'ZJVnsLni0DOLrsQML2rfLQ', 0, FALSE, FALSE, TRUE, NULL, TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO activity_role (id, activity_id, user_account_id, role, granted_at)
VALUES (900340, 900201, 900140, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01')
ON CONFLICT DO NOTHING;

-- UC-011 A4: the disabled User Account has a Passkey too, disabled with it
UPDATE user_account
SET passkey_user_handle = 'pY-7b2XWeHnJOX_ZxtBoeeDp_SRxcNE50CbraMX8UmJSePwbQIr4uMWaqM8o5HfQq9yLe6tWVZJgnoMpPAMBlA'
WHERE id = 900103;

INSERT INTO sign_in_method (id, user_account_id, method_type, credential, passkey_credential_id,
                            passkey_signature_count, passkey_backup_eligible, passkey_backed_up, passkey_user_verified,
                            enabled, created_at)
VALUES (900142, 900103, 'Passkey',
        'pQECAyYgASFYIP2D19xG_hvRmmCOuOrRXdtoGVjutR4hQFNlA1VKKitBIlggfRvpmio7vKQqpZe3oqRc7QnBn9mzNy00KIn1EVANlns',
        'FQyfdzXfFCneMo1SxTWWfw', 0, FALSE, FALSE, TRUE, FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01')
ON CONFLICT DO NOTHING;

-- UC-011 A13, BR-001 (UC-049 BR-002): a Platform Host whose password has no Second Factor, without an Activity.
INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, created_at)
VALUES (900133, '00000000-0000-4000-8000-000000900133', 'pia.platform@example.test', 'Pia Platform', 'Active', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
VALUES (900133, 900133, 'Password',
        '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg', NULL, TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01')
ON CONFLICT DO NOTHING;

-- UC-011 A14, BR-011: Rik Herstel signs in with a Recovery Code in place of the code of his Second Factor. His set
-- has 10 codes, test values stored as their SHA-256 hash; fghjk34567 is used already. Fixed ids from 900180.
INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, created_at)
VALUES (900190, '00000000-0000-4000-8000-000000900190', 'rik.herstel@example.test', 'Rik Herstel', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
VALUES (900190, 900190, 'Password',
        '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg',
        'v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO recovery_code (id, sign_in_method_id, code_hash, created_at, used_at)
SELECT code.id, 900190, encode(sha256(convert_to(code.code, 'UTF8')), 'hex'),
       TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', code.used_at
FROM (VALUES (900180, 'abcde23456', NULL::TIMESTAMP WITH TIME ZONE),
             (900181, 'fghjk34567', TIMESTAMP WITH TIME ZONE '2026-03-10 10:00:00+01'),
             (900182, 'mnpqr45678', NULL), (900183, 'stuvw56789', NULL), (900184, 'xyzab67892', NULL),
             (900185, 'cdefg78923', NULL), (900186, 'hjkmn89234', NULL), (900187, 'pqrst92345', NULL),
             (900188, 'uvwxy23457', NULL), (900189, 'zabcd34568', NULL)) AS code (id, code, used_at)
ON CONFLICT (id) DO UPDATE SET used_at = EXCLUDED.used_at;
