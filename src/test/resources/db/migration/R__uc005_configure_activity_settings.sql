-- Test data of UC-005 Configure Activity Settings: an Activity in status Preparation, one in Active and one in
-- Completed, each with a Supervisor, and a Member. Sara Instellingen also assists in "Sneeuwkamp 2027", to switch
-- to (A6); "Bosklassen 2027" is her Activity selected last, so it is the Selected Activity after sign-in. The other
-- Staff Users have a role in one Activity only. Password and Second Factor as in R__uc011_sign_in.sql. Fixed ids from 905000;
-- the scenarios put the settings back after each run. Safe to run again.

INSERT INTO activity (id, public_id, name, location, planned_start_date, planned_end_date, time_zone, status,
                      bar_session_duration_minutes, multiple_units_allowed, end_of_activity_policy,
                      stopped_automatically, extensions_used, anonymised_at, created_at)
VALUES (905201, '00000000-0000-4000-8000-000000905201', 'Bosklassen 2027', 'Kampterrein De Heide', DATE '2027-10-25', DATE '2027-10-29', 'Europe/Brussels',
        'Preparation', 90, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (905202, '00000000-0000-4000-8000-000000905202', 'Sneeuwkamp 2027', 'Jeugdherberg Het Woud', DATE '2027-02-15', DATE '2027-02-19', 'Europe/Brussels',
        'Active', 90, FALSE, 'Refund', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (905203, '00000000-0000-4000-8000-000000905203', 'Pinksterkamp 2026', 'Kampterrein De Heide', DATE '2026-05-23', DATE '2026-05-25', 'Europe/Brussels',
        'Completed', 75, TRUE, 'Encourage Spending', FALSE, 0, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, disabled_reason, disabled_at,
                          last_selected_activity_id, created_at)
VALUES (905101, '00000000-0000-4000-8000-000000905101', 'sara.instellingen@example.test', 'Sara Instellingen', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, NULL, 905201, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (905102, '00000000-0000-4000-8000-000000905102', 'ada.assistent@example.test', 'Ada Assistent', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (905103, '00000000-0000-4000-8000-000000905103', 'cor.compleet@example.test', 'Cor Compleet', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01'),
       (905104, '00000000-0000-4000-8000-000000905104', 'mona.member@example.test', 'Mona Member', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01', NULL, NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-03-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO sign_in_method (id, user_account_id, method_type, credential, second_factor_credential, enabled, created_at)
SELECT account.id, account.id, 'Password',
       '$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg',
       'v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley', TRUE,
       TIMESTAMP WITH TIME ZONE '2026-03-02 10:00:00+01'
FROM user_account account
WHERE account.id IN (905101, 905102, 905103, 905104)
ON CONFLICT (id) DO UPDATE SET second_factor_credential = EXCLUDED.second_factor_credential;

INSERT INTO activity_role (id, activity_id, user_account_id, role, granted_at)
VALUES (905301, 905201, 905101, 'Primary Supervisor', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (905302, 905202, 905102, 'Assistant Supervisor', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (905303, 905203, 905103, 'Primary Supervisor', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (905304, 905201, 905104, 'Member', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01'),
       (905305, 905202, 905101, 'Assistant Supervisor', TIMESTAMP WITH TIME ZONE '2026-03-03 10:00:00+01')
ON CONFLICT DO NOTHING;
