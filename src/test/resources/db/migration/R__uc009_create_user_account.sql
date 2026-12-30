-- Test data of UC-009 Create User Account: the signed-in Platform Host and existing User Accounts.
-- Fixed ids far above what the sequence hands out; safe to run again.

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, created_at)
VALUES (900001, '00000000-0000-4000-8000-000000900001', 'paula.host@example.test', 'Paula Host', 'Active', TRUE, TIMESTAMP WITH TIME ZONE '2026-01-05 10:00:00+01',
        TIMESTAMP WITH TIME ZONE '2026-01-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO user_account (id, public_id, email, name, status, platform_host, created_at)
VALUES (900002, '00000000-0000-4000-8000-000000900002', 'ilse.invited@example.test', 'Ilse Invited', 'Invited', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-02-01 10:00:00+01')
ON CONFLICT DO NOTHING;

-- UC-009 A1: an existing active and an existing disabled User Account
INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, disabled_reason, disabled_at, created_at)
VALUES (900003, '00000000-0000-4000-8000-000000900003', 'arne.actief@example.test', 'Arne Actief', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-02-02 10:00:00+01', NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-02-01 10:00:00+01'),
       (900004, '00000000-0000-4000-8000-000000900004', 'dirk.disabled@example.test', 'Dirk Disabled', 'Disabled', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-02-02 10:00:00+01', 'Test data: left the platform',
        TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-02-01 10:00:00+01')
ON CONFLICT DO NOTHING;
