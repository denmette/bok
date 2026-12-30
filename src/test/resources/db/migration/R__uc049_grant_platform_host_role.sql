-- Test data of UC-049 Grant Platform Host Role: an active and an invited User Account without the role, and an open
-- and a handled Platform-Level Notification of the Platform Host Paula Host (R__uc009_create_user_account.sql).
-- Gert Gewoon signs in with the test password and Second Factor of R__uc011_sign_in.sql. The scenarios take the
-- role and the copies away again. Fixed ids from 900170; safe to run again.

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, created_at)
VALUES (900170, '00000000-0000-4000-8000-000000900170', 'gert.gewoon@example.test', 'Gert Gewoon', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (900171, '00000000-0000-4000-8000-000000900171', 'ina.nodig@example.test', 'Ina Nodig', 'Invited', FALSE,
        NULL, TIMESTAMP WITH TIME ZONE '2026-12-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
VALUES (900170, 900170, 'Password',
        '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg',
        'v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO notification (id, recipient_id, notification_type, message, action_required, platform_level,
                          notification_group, created_at, handled_at, declined)
VALUES (900570, 900001, 'Sign-in Blocked', 'Test data: an open Platform-Level Notification.', FALSE, TRUE, 900570,
        TIMESTAMP WITH TIME ZONE '2026-03-05 10:00:00+01', NULL, FALSE),
       (900571, 900001, 'Sign-in Blocked', 'Test data: a handled Platform-Level Notification.', FALSE, TRUE, 900571,
        TIMESTAMP WITH TIME ZONE '2026-03-05 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-03-06 10:00:00+01', FALSE)
ON CONFLICT DO NOTHING;
