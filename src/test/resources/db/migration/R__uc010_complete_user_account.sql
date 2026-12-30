-- Test data of UC-010 Complete User Account: invited User Accounts with the Invitations their links carry, and
-- their Pending Assignments. A link carries the token, the database its SHA-256 hash; the tokens are test values
-- (uc010-<name>), which CompleteUserAccountSteps opens. The scenarios set the Invitations, User Accounts and
-- Pending Assignments back to this state before and after each run. Fixed ids from 900150; safe to run again.

INSERT INTO activity (id, public_id, name, location, planned_start_date, planned_end_date, time_zone, status,
                      bar_session_duration_minutes, multiple_units_allowed, end_of_activity_policy,
                      stopped_automatically, extensions_used, anonymised_at, created_at)
VALUES (900207, '00000000-0000-4000-8000-000000900207', 'Lentekamp 2027', 'Kampterrein De Heide', DATE '2027-05-01', DATE '2027-05-05', 'Europe/Brussels',
        'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900208, '00000000-0000-4000-8000-000000900208', 'Meikamp 2027', 'Jeugdherberg Het Woud', DATE '2027-05-20', DATE '2027-05-24', 'Europe/Brussels',
        'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900209, '00000000-0000-4000-8000-000000900209', 'Junikamp 2027', 'Kampterrein De Heide', DATE '2027-06-20', DATE '2027-06-24', 'Europe/Brussels',
        'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, disabled_reason, disabled_at,
                          created_at)
VALUES (900150, '00000000-0000-4000-8000-000000900150', 'ivo.uitgenodigd@example.test', 'Ivo Uitgenodigd', 'Invited', FALSE, NULL, NULL, NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01'),
       (900151, '00000000-0000-4000-8000-000000900151', 'iris.uitgenodigd@example.test', 'Iris Uitgenodigd', 'Invited', FALSE, NULL, NULL, NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01'),
       (900152, '00000000-0000-4000-8000-000000900152', 'evi.verlopen@example.test', 'Evi Verlopen', 'Invited', FALSE, NULL, NULL, NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01'),
       (900153, '00000000-0000-4000-8000-000000900153', 'vera.vervangen@example.test', 'Vera Vervangen', 'Invited', FALSE, NULL, NULL, NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01'),
       (900155, '00000000-0000-4000-8000-000000900155', 'uma.gebruikt@example.test', 'Uma Gebruikt', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-12-02 10:00:00+01', NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01'),
       (900156, '00000000-0000-4000-8000-000000900156', 'dirk.uitgeschakeld@example.test', 'Dirk Uitgeschakeld', 'Disabled', FALSE, NULL,
        'Test data: left the platform', TIMESTAMP WITH TIME ZONE '2026-12-03 10:00:00+01',
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01'),
       (900157, '00000000-0000-4000-8000-000000900157', 'paula.primair@example.test', 'Paula Primair', 'Invited', FALSE, NULL, NULL, NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01'),
       (900158, '00000000-0000-4000-8000-000000900158', 'otto.oud@example.test', 'Otto Oud', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900159, '00000000-0000-4000-8000-000000900159', 'nora.nogmaals@example.test', 'Nora Nogmaals', 'Invited', FALSE, NULL, NULL, NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01'),
       (900160, '00000000-0000-4000-8000-000000900160', 'wout.uitgenodigd@example.test', 'Wout Uitgenodigd', 'Invited', FALSE, NULL, NULL, NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01')
ON CONFLICT DO NOTHING;

-- Valid Invitations, handed over a day ago; an expired one (Evi); an earlier one of Vera that her newer one made
-- invalid; a used one (Uma); and a valid one of a disabled User Account (Dirk).
INSERT INTO invitation (id, user_account_id, token_hash, handover_at, expires_at, used_at, invalidated_at)
VALUES (900150, 900150, encode(sha256(convert_to('uc010-ivo', 'UTF8')), 'hex'), now() - INTERVAL '1 day',
        now() + INTERVAL '13 days', NULL, NULL),
       (900151, 900151, encode(sha256(convert_to('uc010-iris', 'UTF8')), 'hex'), now() - INTERVAL '1 day',
        now() + INTERVAL '13 days', NULL, NULL),
       (900152, 900152, encode(sha256(convert_to('uc010-evi', 'UTF8')), 'hex'), now() - INTERVAL '15 days',
        now() - INTERVAL '1 day', NULL, NULL),
       (900153, 900153, encode(sha256(convert_to('uc010-vera-earlier', 'UTF8')), 'hex'),
        now() - INTERVAL '3 days', now() + INTERVAL '11 days', NULL, now() - INTERVAL '1 day'),
       (900154, 900153, encode(sha256(convert_to('uc010-vera-newer', 'UTF8')), 'hex'), now() - INTERVAL '1 day',
        now() + INTERVAL '13 days', NULL, NULL),
       (900155, 900155, encode(sha256(convert_to('uc010-uma', 'UTF8')), 'hex'), now() - INTERVAL '2 days',
        now() + INTERVAL '12 days', now() - INTERVAL '1 day', NULL),
       (900156, 900156, encode(sha256(convert_to('uc010-dirk', 'UTF8')), 'hex'), now() - INTERVAL '1 day',
        now() + INTERVAL '13 days', NULL, NULL),
       (900157, 900157, encode(sha256(convert_to('uc010-paula', 'UTF8')), 'hex'), now() - INTERVAL '1 day',
        now() + INTERVAL '13 days', NULL, NULL),
       (900159, 900159, encode(sha256(convert_to('uc010-nora', 'UTF8')), 'hex'), now() - INTERVAL '1 day',
        now() + INTERVAL '13 days', NULL, NULL),
       (900160, 900160, encode(sha256(convert_to('uc010-wout', 'UTF8')), 'hex'), now() - INTERVAL '1 day',
        now() + INTERVAL '13 days', NULL, NULL)
ON CONFLICT DO NOTHING;

-- Otto Oud is the Primary Supervisor of Lentekamp 2027, whom Paula Primair replaces and who keeps the role Member
-- (UC-004 BR-003).
INSERT INTO activity_role (id, activity_id, user_account_id, role, granted_at)
VALUES (900350, 900207, 900158, 'Primary Supervisor', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO pending_assignment (id, activity_id, email, role, former_primary_keeps_member, created_at, created_by_id)
VALUES (900450, 900208, 'ivo.uitgenodigd@example.test', 'Member', NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01', 900001),
       (900451, 900207, 'paula.primair@example.test', 'Primary Supervisor', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01', 900001),
       (900452, 900208, 'nora.nogmaals@example.test', 'Member', NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01', 900001),
       (900453, 900208, 'wout.uitgenodigd@example.test', 'Member', NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01', 900001),
       (900454, 900209, 'wout.uitgenodigd@example.test', 'Member', NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01', 900001)
ON CONFLICT DO NOTHING;

-- UC-010 step 6: Fien Uitgenodigd claims the Primary Supervisor appointment of Oogstkamp 2027, where Frans Vroeger,
-- the current Primary Supervisor, does not keep the role Member (UC-004 BR-003); Greet Uitgenodigd claims the one
-- of Najaarskamp 2027, which has no Primary Supervisor and an open notification group that says so (UC-040 BR-008).
INSERT INTO activity (id, public_id, name, location, planned_start_date, planned_end_date, time_zone, status,
                      bar_session_duration_minutes, multiple_units_allowed, end_of_activity_policy,
                      stopped_automatically, extensions_used, anonymised_at, created_at)
VALUES (900210, '00000000-0000-4000-8000-000000900210', 'Oogstkamp 2027', 'Kampterrein De Heide', DATE '2027-09-10', DATE '2027-09-14', 'Europe/Brussels',
        'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900211, '00000000-0000-4000-8000-000000900211', 'Najaarskamp 2027', 'Jeugdherberg Het Woud', DATE '2027-11-01', DATE '2027-11-05', 'Europe/Brussels',
        'Preparation', 60, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, disabled_reason, disabled_at,
                          created_at)
VALUES (900161, '00000000-0000-4000-8000-000000900161', 'fien.uitgenodigd@example.test', 'Fien Uitgenodigd', 'Invited', FALSE, NULL, NULL, NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01'),
       (900162, '00000000-0000-4000-8000-000000900162', 'frans.vroeger@example.test', 'Frans Vroeger', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900163, '00000000-0000-4000-8000-000000900163', 'greet.uitgenodigd@example.test', 'Greet Uitgenodigd', 'Invited', FALSE, NULL, NULL, NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO invitation (id, user_account_id, token_hash, handover_at, expires_at, used_at, invalidated_at)
VALUES (900161, 900161, encode(sha256(convert_to('uc010-fien', 'UTF8')), 'hex'), now() - INTERVAL '1 day',
        now() + INTERVAL '13 days', NULL, NULL),
       (900163, 900163, encode(sha256(convert_to('uc010-greet', 'UTF8')), 'hex'), now() - INTERVAL '1 day',
        now() + INTERVAL '13 days', NULL, NULL)
ON CONFLICT DO NOTHING;

INSERT INTO activity_role (id, activity_id, user_account_id, role, granted_at)
VALUES (900351, 900210, 900162, 'Primary Supervisor', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO pending_assignment (id, activity_id, email, role, former_primary_keeps_member, created_at, created_by_id)
VALUES (900455, 900210, 'fien.uitgenodigd@example.test', 'Primary Supervisor', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01', 900001),
       (900456, 900211, 'greet.uitgenodigd@example.test', 'Primary Supervisor', NULL,
        TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01', 900001)
ON CONFLICT DO NOTHING;

INSERT INTO notification (id, recipient_id, activity_id, notification_type, message, action_required, platform_level,
                          notification_group, created_at, declined)
VALUES (900561, 900001, 900211, 'No Primary Supervisor', 'Najaarskamp 2027 heeft geen hoofdverantwoordelijke.', TRUE,
        TRUE, 900561, TIMESTAMP WITH TIME ZONE '2026-03-05 10:00:00+01', FALSE)
ON CONFLICT DO NOTHING;

-- UC-010 step 6, A2, BR-002: Helga Host was granted the Platform Host role while invited (UC-049 A1).
INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, disabled_reason, disabled_at,
                          created_at)
VALUES (900164, '00000000-0000-4000-8000-000000900164', 'helga.host@example.test', 'Helga Host', 'Invited', TRUE, NULL,
        NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO invitation (id, user_account_id, token_hash, handover_at, expires_at, used_at, invalidated_at)
VALUES (900164, 900164, encode(sha256(convert_to('uc010-helga', 'UTF8')), 'hex'), now() - INTERVAL '1 day',
        now() + INTERVAL '13 days', NULL, NULL)
ON CONFLICT DO NOTHING;
