-- Test data of UC-048 Manage Own User Account: Staff Users with a password and Second Factor and a Passkey, with a
-- Passkey only, with a password without Second Factor, a Platform Host, and a Staff User whose address is taken.
-- The password of every test User Account is Kampvuur-2027!, a test value; the secret of the Second Factor is
-- GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ, stored encrypted (C-024) with the test key of
-- src/test/resources/config/application.properties; the private keys of the Passkeys are in ManageOwnUserAccountSteps,
-- for the test device. Fixed ids from 900700. The scenarios run this file again afterwards, so every statement puts
-- its rows back as they are here.

DELETE FROM email_change_request WHERE user_account_id BETWEEN 900700 AND 900799;
DELETE FROM recovery_code WHERE sign_in_method_id BETWEEN 900700 AND 900799 AND id NOT BETWEEN 900720 AND 900729;
DELETE FROM sign_in_method WHERE user_account_id BETWEEN 900700 AND 900799 AND id NOT BETWEEN 900700 AND 900799;

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, passkey_user_handle,
                          created_at)
VALUES (900701, '00000000-0000-4000-8000-000000900701', 'mara.mijn@example.test', 'Mara Mijn', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
        '-tdVMZU1ikCB-UVy7XfgJY1fAZ5jcrO4lFsU0EMqmqKtzixxZ8PJ8z-0dWfLg_0qtKMe79t2dHe4TXmZnsRHOg',
        TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900702, '00000000-0000-4000-8000-000000900702', 'piet.passkey@example.test', 'Piet Passkey', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
        'wTZii1S0rXPMCron1SYpJlnwo9Uci3HpGzG7Pbs7QIwfqBqhbtzkzk_6Cp_Vj8dyBvEuumMdqdweE1kzT2wBTw',
        TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900703, '00000000-0000-4000-8000-000000900703', 'olaf.open@example.test', 'Olaf Open', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900704, '00000000-0000-4000-8000-000000900704', 'paula.platform@example.test', 'Paula Platform', 'Active',
        TRUE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL,
        TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900705, '00000000-0000-4000-8000-000000900705', 'tom.taken@example.test', 'Tom Taken', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT (id) DO UPDATE SET email = EXCLUDED.email, name = EXCLUDED.name, platform_host = EXCLUDED.platform_host,
                               passkey_user_handle = EXCLUDED.passkey_user_handle, last_sign_in_at = NULL;

-- the passwords: with a Second Factor, except the one of Olaf; Piet has none
INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
SELECT account.id, account.id, 'Password',
       '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg',
       CASE WHEN account.id = 900703 THEN NULL
            ELSE 'v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley' END,
       TRUE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01'
FROM user_account account
WHERE account.id IN (900701, 900703, 900704, 900705)
ON CONFLICT (id) DO UPDATE SET credential = EXCLUDED.credential,
                               second_factor_credential = EXCLUDED.second_factor_credential;

-- the Recovery Codes of Mara (UC-048 step 2, A17): a set of 10 test values, stored as their SHA-256 hash, 3 used
INSERT INTO recovery_code (id, sign_in_method_id, code_hash, created_at, used_at)
SELECT code.id, 900701, encode(sha256(convert_to('mara' || code.id, 'UTF8')), 'hex'),
       TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01',
       CASE WHEN code.id < 900723 THEN TIMESTAMP WITH TIME ZONE '2026-03-10 10:00:00+01' END
FROM generate_series(900720, 900729) AS code (id)
ON CONFLICT (id) DO UPDATE SET used_at = EXCLUDED.used_at;

-- the Passkeys: the one of Mara with the name its device gave it, the one of Piet without
INSERT INTO sign_in_method (id, user_account_id, method_type, credential, passkey_credential_id,
                            passkey_signature_count, passkey_backup_eligible, passkey_backed_up, passkey_user_verified,
                            passkey_label, enabled, created_at)
VALUES (900711, 900701, 'Passkey',
        'pQECAyYgASFYIJkWWxtGdOI1CF76AMMwjpu8d2Pa0IVO4By_kuGAeQCSIlggR7r8lYpxxynf837f-B7q2SzSv-lifk_9dNOOoUBl0G4',
        'zO5R23AwZ3KiTl1_bkpdsg', 0, FALSE, FALSE, TRUE, 'MacBook van Mara', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-05 10:00:00+01'),
       (900712, 900702, 'Passkey',
        'pQECAyYgASFYIL1lrqYheSiU6v1enkWj5ZbGV2oovnrn4BTSry86IdTlIlggtpswJnd39f5Ng4c7jBFVUiumAa-541CfciCCy12S4_U',
        'bKqxst7FTYrUs7ddeW-vUw', 0, FALSE, FALSE, TRUE, NULL, TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-06 10:00:00+01')
ON CONFLICT (id) DO UPDATE SET passkey_signature_count = 0, passkey_backed_up = FALSE,
                               passkey_label = EXCLUDED.passkey_label, passkey_last_used_at = NULL;

-- UC-048 step 2: the Passkey of Mara was last used on 8 March 2026; the one of Piet was never used
UPDATE sign_in_method SET passkey_last_used_at = TIMESTAMP WITH TIME ZONE '2026-03-08 10:00:00+01'
WHERE id = 900711;
