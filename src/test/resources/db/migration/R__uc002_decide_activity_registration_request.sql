-- Test data of UC-002 Decide Activity Registration Request: a pending public request, a pending request
-- submitted in the application by a Requester with a User Account, and a request that is decided already.
-- The scenarios put every request they decide back to pending. Fixed ids from 900400; safe to run again.

INSERT INTO user_account (id, email, name, status, platform_host, completed_at, created_at)
VALUES (900401, 'rob.requester@example.test', 'Rob Requester', 'Active', FALSE,
        TIMESTAMP WITH TIME ZONE '2026-02-02 10:00:00+01', TIMESTAMP WITH TIME ZONE '2026-02-01 10:00:00+01'),
       (900402, 'hanna.host@example.test', 'Hanna Host', 'Active', TRUE,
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
