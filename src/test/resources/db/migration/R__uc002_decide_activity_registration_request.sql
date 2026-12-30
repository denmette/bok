-- Test data of UC-002 Decide Activity Registration Request: a pending public request, a pending request
-- submitted in the application by a Requester with a User Account, a request that is decided already, a pending
-- request of a Requester whose User Account is Deleted, and a pending public request whose contact email address
-- is that of a User Account. The scenarios put every request they decide back to pending. Fixed ids from 900400;
-- safe to run again.

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, created_at)
VALUES (900401, '00000000-0000-4000-8000-000000900401', 'rob.requester@example.test', 'Rob Requester', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-02-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-02-01 10:00:00+01'),
       (900402, '00000000-0000-4000-8000-000000900402', 'hanna.host@example.test', 'Hanna Host', 'Active', TRUE,
        TIMESTAMP WITH TIME ZONE '2026-02-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-02-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO activity_registration_request (id, activity_name, planned_start_date, planned_end_date, location,
                                           proposed_supervisor_name, contact_email, source, requester_id, status,
                                           confirmation_token_hash, confirmation_sent_at, confirmed_at,
                                           submitted_at)
VALUES (900411, 'Herfstkamp KSA', DATE '2027-10-25', DATE '2027-10-29', 'Kampplaats Lommel', 'Hilde Herfst',
        'hilde.herfst@example.test', 'Public', NULL, 'Pending', 'uc002-hilde-1',
        TIMESTAMP WITH TIME ZONE '2026-11-02 09:00:00+01', TIMESTAMP WITH TIME ZONE '2026-11-02 09:30:00+01',
        TIMESTAMP WITH TIME ZONE '2026-11-02 09:00:00+01'),
       (900412, 'Krokuskamp Scouts', DATE '2028-02-28', DATE '2028-03-03', 'Hopper Hut', 'Rob Requester',
        'rob.requester@example.test', 'Application', 900401, 'Pending', NULL, NULL, NULL,
        TIMESTAMP WITH TIME ZONE '2026-11-05 14:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO activity_registration_request (id, activity_name, planned_start_date, planned_end_date, location,
                                           proposed_supervisor_name, contact_email, source, status,
                                           confirmation_token_hash, confirmation_sent_at, confirmed_at,
                                           submitted_at, decided_at, decided_by_id, decision_explanation)
VALUES (900413, 'Zomerbivak Gidsen', DATE '2027-08-02', DATE '2027-08-06', 'Kampplaats Lommel', 'Greet Gids',
        'greet.gids@example.test', 'Public', 'Rejected', 'uc002-greet-1',
        TIMESTAMP WITH TIME ZONE '2026-10-01 09:00:00+02', TIMESTAMP WITH TIME ZONE '2026-10-01 09:30:00+02',
        TIMESTAMP WITH TIME ZONE '2026-10-01 09:00:00+02', TIMESTAMP WITH TIME ZONE '2026-10-03 09:00:00+02', 900402,
        'Test data: the location is taken.')
ON CONFLICT DO NOTHING;

-- A Requester whose User Account is Deleted (UC-042), with a pending request submitted in the application, and a
-- User Account whose email address is the contact email address of a pending public request (BR-005).
INSERT INTO user_account (id, public_id, email, name, status, platform_host, deleted_at, created_at)
VALUES (900403, '00000000-0000-4000-8000-000000900403', NULL, NULL, 'Deleted', FALSE, TIMESTAMP WITH TIME ZONE '2026-11-20 10:00:00+01',
        TIMESTAMP WITH TIME ZONE '2026-02-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO user_account (id, public_id, email, name, status, platform_host, completed_at, created_at)
VALUES (900404, '00000000-0000-4000-8000-000000900404', 'lotte.leiding@example.test', 'Lotte Leiding', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-02-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-02-01 10:00:00+01')
ON CONFLICT DO NOTHING;

INSERT INTO activity_registration_request (id, activity_name, planned_start_date, planned_end_date, location,
                                           proposed_supervisor_name, contact_email, source, requester_id, status,
                                           confirmation_token_hash, confirmation_sent_at, confirmed_at,
                                           submitted_at)
VALUES (900414, 'Winterkamp Chiro', DATE '2027-12-27', DATE '2027-12-31', 'Heide Hut', 'Dirk Deleted',
        'dirk.deleted@example.test', 'Application', 900403, 'Pending', NULL, NULL, NULL,
        TIMESTAMP WITH TIME ZONE '2026-11-06 10:00:00+01'),
       (900415, 'Lentekamp Leiding', DATE '2028-04-10', DATE '2028-04-14', 'Kampplaats Lommel', 'Lotte Leiding',
        'lotte.leiding@example.test', 'Public', NULL, 'Pending', 'uc002-lotte-1',
        TIMESTAMP WITH TIME ZONE '2026-11-07 09:00:00+01', TIMESTAMP WITH TIME ZONE '2026-11-07 09:30:00+01',
        TIMESTAMP WITH TIME ZONE '2026-11-07 09:00:00+01')
ON CONFLICT DO NOTHING;
