-- Test data of UC-009 Create User Account: the signed-in Platform Host and an existing invited User Account.
-- Fixed ids far above what the sequence hands out; safe to run again.

INSERT INTO user_account (id, email, name, status, platform_host, completed_at, failed_sign_in_count, created_at)
VALUES (900001, 'paula.host@example.test', 'Paula Host', 'Active', TRUE, TIMESTAMP WITH TIME ZONE '2026-01-05 10:00:00+01', 0,
        TIMESTAMP WITH TIME ZONE '2026-01-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO user_account (id, email, name, status, platform_host, failed_sign_in_count, created_at)
VALUES (900002, 'ilse.invited@example.test', 'Ilse Invited', 'Invited', FALSE, 0,
        TIMESTAMP WITH TIME ZONE '2026-02-01 10:00:00+01')
ON CONFLICT DO NOTHING;
