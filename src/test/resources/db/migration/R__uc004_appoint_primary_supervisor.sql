-- Test data of UC-004 Appoint Primary Supervisor: Activities without and with a Primary Supervisor, User Accounts
-- in every status, existing roles and unclaimed Pending Assignments. The steps delete what the scenarios change
-- and run this file again. Fixed ids from 900500; email addresses end in @uc004.example.test; safe to run again.

-- The signed-in Platform Host, as in R__uc009_create_user_account.sql, which runs after this file.
INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, created_at)
VALUES (900001, '00000000-0000-4000-8000-000000900001', 'paula.host@example.test', 'Paula Host', 'Active', TRUE, TIMESTAMP WITH TIME ZONE '2026-01-05 10:00:00+01',
        TIMESTAMP WITH TIME ZONE '2026-01-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO activity (id, public_id, name, location, planned_start_date, planned_end_date, time_zone, status,
                      bar_session_duration_minutes, multiple_units_allowed, end_of_activity_policy,
                      stopped_automatically, extensions_used, anonymised_at, created_at)
VALUES (900501, '00000000-0000-4000-8000-000000900501', 'Sinterklaaskamp 2027', 'Jeugdherberg De Linde', DATE '2027-12-20', DATE '2027-12-23', 'Europe/Brussels',
        'Preparation', 90, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-11-01 10:00:00+01'),
       (900502, '00000000-0000-4000-8000-000000900502', 'Pinksterkamp 2027', 'Kampterrein Het Ven', DATE '2027-05-15', DATE '2027-05-17', 'Europe/Brussels',
        'Active', 90, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-11-01 10:00:00+01'),
       (900503, '00000000-0000-4000-8000-000000900503', 'Allerheiligenkamp 2027', 'Kampterrein Het Ven', DATE '2027-10-25', DATE '2027-10-29', 'Europe/Brussels',
        'Preparation', 90, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-11-01 10:00:00+01'),
       (900504, '00000000-0000-4000-8000-000000900504', 'Voorjaarskamp 2024', 'Kampterrein Het Ven', DATE '2024-04-01', DATE '2024-04-05', 'Europe/Brussels',
        'Anonymised', 90, FALSE, 'Refund', FALSE, 0, TIMESTAMP WITH TIME ZONE '2024-05-01 10:00:00+02',
        TIMESTAMP WITH TIME ZONE '2024-01-01 10:00:00+01')
ON CONFLICT DO NOTHING;

-- A Completed and an Interrupted Activity, which are offered, and one Cancelled from Preparation, which is not
-- (UC-004 precondition).
INSERT INTO activity (id, public_id, name, location, planned_start_date, planned_end_date, time_zone, status,
                      bar_session_duration_minutes, multiple_units_allowed, end_of_activity_policy, stopped_at,
                      stopped_by_id, stopped_automatically, extensions_used, anonymised_at, created_at)
VALUES (900505, '00000000-0000-4000-8000-000000900505', 'Zomerkamp 2026', 'Kampterrein Het Ven', DATE '2026-07-10', DATE '2026-07-20', 'Europe/Brussels',
        'Completed', 90, FALSE, 'Refund', NULL, NULL, FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-01-10 10:00:00+01'),
       (900506, '00000000-0000-4000-8000-000000900506', 'Herfstkamp 2026', 'Kampterrein Het Ven', DATE '2026-10-26', DATE '2026-10-30', 'Europe/Brussels',
        'Interrupted', 90, FALSE, 'Refund', TIMESTAMP WITH TIME ZONE '2026-10-27 10:00:00+01', 900001, FALSE, 0,
        NULL, TIMESTAMP WITH TIME ZONE '2026-06-01 10:00:00+02'),
       (900507, '00000000-0000-4000-8000-000000900507', 'Kerstkamp 2026', 'Kampterrein Het Ven', DATE '2026-12-27', DATE '2026-12-30', 'Europe/Brussels',
        'Cancelled', 90, FALSE, 'Refund', TIMESTAMP WITH TIME ZONE '2026-11-15 10:00:00+01', 900001, FALSE, 0,
        NULL, TIMESTAMP WITH TIME ZONE '2026-09-01 10:00:00+02')
ON CONFLICT DO NOTHING;

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, disabled_reason, disabled_at,
                          created_at)
VALUES (900511, '00000000-0000-4000-8000-000000900511', 'ali.actief@uc004.example.test', 'Ali Actief', 'Active', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900512, '00000000-0000-4000-8000-000000900512', 'iris.invited@uc004.example.test', 'Iris Invited', 'Invited', FALSE, NULL, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900513, '00000000-0000-4000-8000-000000900513', 'dirk.disabled@uc004.example.test', 'Dirk Disabled', 'Disabled', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', 'Test data: left the youth movement.',
        TIMESTAMP WITH TIME ZONE '2026-06-01 10:00:00+02', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900514, '00000000-0000-4000-8000-000000900514', 'pia.primair@uc004.example.test', 'Pia Primair', 'Active', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900515, '00000000-0000-4000-8000-000000900515', 'mo.member@uc004.example.test', 'Mo Member', 'Active', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900516, '00000000-0000-4000-8000-000000900516', 'anouk.assistent@uc004.example.test', 'Anouk Assistent', 'Active', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900517, '00000000-0000-4000-8000-000000900517', 'ivo.invited@uc004.example.test', 'Ivo Invited', 'Invited', FALSE, NULL, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900518, '00000000-0000-4000-8000-000000900518', 'daan.disabled@uc004.example.test', 'Daan Disabled', 'Disabled', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', 'Test data: asked for a break.',
        TIMESTAMP WITH TIME ZONE '2026-06-01 10:00:00+02', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900519, '00000000-0000-4000-8000-000000900519', 'aaron.actief@uc004.example.test', 'Aaron Actief', 'Active', FALSE, TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO activity_role (id, activity_id, user_account_id, role, granted_at)
VALUES (900521, 900502, 900514, 'Primary Supervisor', TIMESTAMP WITH TIME ZONE '2026-11-02 10:00:00+01'),
       (900522, 900502, 900515, 'Member', TIMESTAMP WITH TIME ZONE '2026-11-02 10:00:00+01'),
       (900523, 900503, 900516, 'Assistant Supervisor', TIMESTAMP WITH TIME ZONE '2026-11-02 10:00:00+01'),
       -- a Completed or Interrupted Activity always has a Primary Supervisor (UC-004 BR-001)
       (900524, 900505, 900514, 'Primary Supervisor', TIMESTAMP WITH TIME ZONE '2026-02-01 10:00:00+01'),
       (900525, 900506, 900514, 'Primary Supervisor', TIMESTAMP WITH TIME ZONE '2026-07-01 10:00:00+02')
ON CONFLICT DO NOTHING;

INSERT INTO pending_assignment (id, activity_id, email, role, former_primary_keeps_member, created_at, created_by_id)
VALUES (900531, 900503, 'ivo.invited@uc004.example.test', 'Member', NULL,
        TIMESTAMP WITH TIME ZONE '2026-11-03 10:00:00+01', 900001),
       (900532, 900503, 'daan.disabled@uc004.example.test', 'Member', NULL,
        TIMESTAMP WITH TIME ZONE '2026-11-03 10:00:00+01', 900001),
       (900533, 900503, 'aaron.actief@uc004.example.test', 'Member', NULL,
        TIMESTAMP WITH TIME ZONE '2026-11-03 10:00:00+01', 900001)
ON CONFLICT DO NOTHING;

-- An earlier Invitation of Iris Invited, still valid, that a new Invitation makes invalid (UC-043 BR-002), and
-- links that are no longer valid and must stay so (UC-004 Post-F-4): a used one of Iris, an expired one of Ivo.
INSERT INTO invitation (id, user_account_id, token_hash, handover_at, expires_at)
VALUES (900541, 900512, 'uc004-iris-earlier', TIMESTAMP WITH TIME ZONE '2026-12-20 10:00:00+01',
        TIMESTAMP WITH TIME ZONE '2027-01-03 10:00:00+01'),
       (900543, 900517, 'uc004-ivo-expired', TIMESTAMP WITH TIME ZONE '2026-11-01 10:00:00+01',
        TIMESTAMP WITH TIME ZONE '2026-11-15 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO invitation (id, user_account_id, token_hash, handover_at, expires_at, used_at)
VALUES (900542, 900512, 'uc004-iris-used', TIMESTAMP WITH TIME ZONE '2026-10-01 10:00:00+02',
        TIMESTAMP WITH TIME ZONE '2026-10-15 10:00:00+02', TIMESTAMP WITH TIME ZONE '2026-10-02 10:00:00+02')
ON CONFLICT DO NOTHING;

-- A deleted User Account, which has neither name nor email address and is never found (UC-004 BR-007).
INSERT INTO user_account (id, public_id, email, name, status, platform_host, deleted_at, created_at)
VALUES (900520, '00000000-0000-4000-8000-000000900520', NULL, NULL, 'Deleted', FALSE, TIMESTAMP WITH TIME ZONE '2026-06-01 10:00:00+02',
        TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

-- A notification of Pia Primair about Pinksterkamp 2027, hidden when she loses all access (UC-004 BR-003), and
-- the open notification group that Sinterklaaskamp 2027 has no Primary Supervisor (UC-006 A1, UC-040 BR-008).
INSERT INTO notification (id, recipient_id, activity_id, notification_type, message, action_required, platform_level,
                          notification_group, created_at, declined)
VALUES (900551, 900514, 900502, 'Activity Notice', 'Test data: a notice about Pinksterkamp 2027.', FALSE, FALSE,
        900551, TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01', FALSE),
       (900552, 900001, 900501, 'No Primary Supervisor', 'Test data: Sinterklaaskamp 2027 has no Primary Supervisor.',
        TRUE, TRUE, 900552, TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01', FALSE)
ON CONFLICT DO NOTHING;
