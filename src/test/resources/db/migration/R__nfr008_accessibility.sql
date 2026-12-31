-- Test data of the NFR-008 accessibility checks (src/test/java/dev/casteels/baropkamp/e2e/AccessibilityIT.java): the
-- User Accounts, Invitations, Activity and Activity Registration Request that the checks change, so that they take
-- nothing other tests rely on. The password of every test User Account is Kampvuur-2027!, a test value; the secret of
-- the Second Factor is the one of R__uc011_sign_in.sql. Repeatable migrations run in name order and this one comes
-- first, so it refers to no rows of the others. Fixed ids from 900900; safe to run again.

INSERT INTO activity (id, public_id, name, location, planned_start_date, planned_end_date, time_zone, status,
                      bar_session_duration_minutes, multiple_units_allowed, end_of_activity_policy,
                      stopped_automatically, extensions_used, anonymised_at, created_at)
VALUES (900901, '00000000-0000-4000-8000-000000900901', 'Toegankelijkheidskamp 2027', 'Kampterrein De Heide',
        DATE '2027-08-10', DATE '2027-08-14', 'Europe/Brussels', 'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL,
        TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900902, '00000000-0000-4000-8000-000000900902', 'Toegankelijkheidsweekend 2027', 'Jeugdherberg Het Woud',
        DATE '2027-09-03', DATE '2027-09-05', 'Europe/Brussels', 'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL,
        TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900903, '00000000-0000-4000-8000-000000900903', 'Toegankelijkheidsbivak 2027', 'Kampterrein De Heide',
        DATE '2027-10-01', DATE '2027-10-03', 'Europe/Brussels', 'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL,
        TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, passkey_user_handle,
                          created_at)
VALUES (900901, '00000000-0000-4000-8000-000000900901', 'sofie.instellen@example.test', 'Sofie Instellen', 'Active',
        FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900902, '00000000-0000-4000-8000-000000900902', 'kris.keuze@example.test', 'Kris Keuze', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900903, '00000000-0000-4000-8000-000000900903', 'noor.niemand@example.test', 'Noor Niemand', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900904, '00000000-0000-4000-8000-000000900904', 'hans.hostmans@example.test', 'Hans Hostmans', 'Active', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900905, '00000000-0000-4000-8000-000000900905', 'mats.mijn@example.test', 'Mats Mijn', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', 'bmZyMDA4LXRlc3QtdXNlci1oYW5kbGUtb2YtbWF0cy1taWpu',
        TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900906, '00000000-0000-4000-8000-000000900906', 'gwen.grant@example.test', 'Gwen Grant', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900907, '00000000-0000-4000-8000-000000900907', 'gijs.grant@example.test', 'Gijs Grant', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900908, '00000000-0000-4000-8000-000000900908', 'ruben.reset@example.test', 'Ruben Reset', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900909, '00000000-0000-4000-8000-000000900909', 'roos.reset@example.test', 'Roos Reset', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900910, '00000000-0000-4000-8000-000000900910', 'ada.aanstelling@example.test', 'Ada Aanstelling', 'Active',
        FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900911, '00000000-0000-4000-8000-000000900911', 'iben.uitnodiging@example.test', 'Iben Uitnodiging', 'Invited',
        FALSE, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01'),
       (900912, '00000000-0000-4000-8000-000000900912', 'pepijn.passkey@example.test', 'Pepijn Passkey', 'Invited',
        FALSE, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01'),
       (900913, '00000000-0000-4000-8000-000000900913', 'pol.primair@example.test', 'Pol Primair', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

-- the passwords: Sofie (UC-046) and Hans (UC-011 A13) without a Second Factor, the others with one
INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
SELECT account.id, account.id, 'Password',
       '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg',
       CASE WHEN account.id IN (900901, 900904) THEN NULL
            ELSE 'v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley' END,
       TRUE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01'
FROM user_account account
WHERE account.id IN (900901, 900902, 900903, 900904, 900905, 900906, 900907, 900908, 900909, 900910, 900913)
ON CONFLICT DO NOTHING;

-- the Passkey of Mats (UC-048 A8, A18), with the public key of the one of Mara in R__uc048_manage_own_user_account.sql
INSERT INTO sign_in_method (id, user_account_id, method_type, credential, passkey_credential_id,
                            passkey_signature_count, passkey_backup_eligible, passkey_backed_up, passkey_user_verified,
                            passkey_label, enabled, created_at)
VALUES (900915, 900905, 'Passkey',
        'pQECAyYgASFYIJkWWxtGdOI1CF76AMMwjpu8d2Pa0IVO4By_kuGAeQCSIlggR7r8lYpxxynf837f-B7q2SzSv-lifk_9dNOOoUBl0G4',
        'bmZyMDA4LXBhc3NrZXktbWF0cw', 0, FALSE, FALSE, TRUE, 'Laptop van Mats', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-05 10:00:00+01')
ON CONFLICT DO NOTHING;

-- Kris chooses one of two Activities (UC-011 A9, UC-016); Sofie has one; Pol is the Primary Supervisor whom Ada
-- replaces (UC-004 A4)
INSERT INTO activity_role (id, activity_id, user_account_id, role, granted_at)
VALUES (900901, 900902, 900902, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (900902, 900903, 900902, 'Assistant Supervisor', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (900903, 900902, 900901, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (900904, 900901, 900913, 'Primary Supervisor', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01')
ON CONFLICT DO NOTHING;

-- the Invitations of Iben (UC-010 A2, with a password) and Pepijn (UC-010 A1, with a Passkey); a link carries the
-- token, the database its SHA-256 hash
INSERT INTO invitation (id, user_account_id, token_hash, handover_at, expires_at, used_at, invalidated_at)
VALUES (900911, 900911, encode(sha256(convert_to('nfr008-iben', 'UTF8')), 'hex'), now() - INTERVAL '1 day',
        now() + INTERVAL '13 days', NULL, NULL),
       (900912, 900912, encode(sha256(convert_to('nfr008-pepijn', 'UTF8')), 'hex'), now() - INTERVAL '1 day',
        now() + INTERVAL '13 days', NULL, NULL)
ON CONFLICT DO NOTHING;

-- a pending public request that the check of UC-002 approves
INSERT INTO activity_registration_request (id, activity_name, planned_start_date, planned_end_date, location,
                                           proposed_supervisor_name, contact_email, source, requester_id, status,
                                           confirmation_token_hash, confirmation_sent_at, confirmed_at,
                                           submitted_at)
VALUES (900901, 'Toegankelijkheidskamp KSA', DATE '2027-08-02', DATE '2027-08-06', 'Kampplaats Lommel', 'Toon Toegang',
        'toon.toegang@example.test', 'Public', NULL, 'Pending', 'nfr008-toon-1',
        TIMESTAMP WITH TIME ZONE '2026-11-03 09:00:00+01', TIMESTAMP WITH TIME ZONE '2026-11-03 09:30:00+01',
        TIMESTAMP WITH TIME ZONE '2026-11-03 09:00:00+01')
ON CONFLICT DO NOTHING;
