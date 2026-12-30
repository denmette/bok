-- Test data of UC-051 Reset Second Factor: a Staff User with a password, a Second Factor, Recovery Codes, a Passkey
-- and a role, one with a password without a Second Factor, and a Platform Host with a Second Factor. The Platform
-- Host who resets is Paula Host (R__uc009_create_user_account.sql). The password of every test User Account is
-- Kampvuur-2027!, a test value; the secret of the Second Factor is the one of R__uc011_sign_in.sql. The Recovery
-- Codes are test values, stored as their SHA-256 hash. Fixed ids from 900800. The scenarios run this file again
-- afterwards, so every statement puts its rows back as they are here.

DELETE FROM recovery_code WHERE sign_in_method_id BETWEEN 900800 AND 900899 AND id NOT BETWEEN 900820 AND 900839;

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, passkey_user_handle,
                          created_at)
VALUES (900801, '00000000-0000-4000-8000-000000900801', 'rob.reset@example.test', 'Rob Reset', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', 'dGVzdC1kYXRhLXVzZXItaGFuZGxlLW9mLXJvYi1yZXNldA',
        TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900802, '00000000-0000-4000-8000-000000900802', 'gina.geen@example.test', 'Gina Geen', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900803, '00000000-0000-4000-8000-000000900803', 'hilde.host@example.test', 'Hilde Host', 'Active', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, platform_host = EXCLUDED.platform_host;

-- the passwords: with a Second Factor, except the one of Gina
INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
SELECT account.id, account.id, 'Password',
       '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg',
       CASE WHEN account.id = 900802 THEN NULL
            ELSE 'v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley' END,
       TRUE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01'
FROM user_account account
WHERE account.id IN (900801, 900802, 900803)
ON CONFLICT (id) DO UPDATE SET credential = EXCLUDED.credential,
                               second_factor_credential = EXCLUDED.second_factor_credential;

-- the Passkey of Rob, which the reset leaves as it is (BR-003)
INSERT INTO sign_in_method (id, user_account_id, method_type, credential, passkey_credential_id,
                            passkey_signature_count, passkey_backup_eligible, passkey_backed_up, passkey_user_verified,
                            passkey_label, enabled, created_at)
VALUES (900811, 900801, 'Passkey',
        'pQECAyYgASFYIJkWWxtGdOI1CF76AMMwjpu8d2Pa0IVO4By_kuGAeQCSIlggR7r8lYpxxynf837f-B7q2SzSv-lifk_9dNOOoUBl0G4',
        'dGVzdC1kYXRhLXBhc3NrZXktcm9i', 0, FALSE, FALSE, TRUE, 'Telefoon van Rob', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-05 10:00:00+01')
ON CONFLICT DO NOTHING;

-- the Recovery Codes of Rob and of Hilde: a set of 10 each
INSERT INTO recovery_code (id, sign_in_method_id, code_hash, created_at, used_at)
SELECT code.id, CASE WHEN code.id < 900830 THEN 900801 ELSE 900803 END,
       encode(sha256(convert_to('reset' || code.id, 'UTF8')), 'hex'), TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
       NULL
FROM generate_series(900820, 900839) AS code (id)
ON CONFLICT (id) DO UPDATE SET used_at = NULL;

-- the role of Rob, which the reset leaves as it is (BR-003)
INSERT INTO activity_role (id, activity_id, user_account_id, role, granted_at)
VALUES (900801, 900201, 900801, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01')
ON CONFLICT DO NOTHING;
