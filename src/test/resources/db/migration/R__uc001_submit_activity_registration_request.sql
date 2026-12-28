-- Test data of UC-001 Submit Activity Registration Request. Fixed ids from 900000; example.test addresses only.

-- BR-005, A5: an address at the limit of 3 unconfirmed requests whose link has not expired
INSERT INTO activity_registration_request (id, activity_name, planned_start_date, planned_end_date, location,
                                           proposed_supervisor_name, contact_email, source, status,
                                           confirmation_token_hash, confirmation_sent_at, submitted_at)
VALUES (900301, 'Paaskamp Chiro', current_date + 60, current_date + 65, 'Kampplaats Lommel', 'Vera Veel',
        'vera.veel@example.test', 'Public', 'Unconfirmed', 'uc001-vera-1', now() - interval '1 day',
        now() - interval '1 day'),
       (900302, 'Zomerkamp Chiro', current_date + 90, current_date + 99, 'Kampplaats Lommel', 'Vera Veel',
        'vera.veel@example.test', 'Public', 'Unconfirmed', 'uc001-vera-2', now() - interval '2 days',
        now() - interval '2 days'),
       (900303, 'Herfstkamp Chiro', current_date + 120, current_date + 122, 'Kampplaats Lommel', 'Vera Veel',
        'vera.veel@example.test', 'Public', 'Unconfirmed', 'uc001-vera-3', now() - interval '6 days',
        now() - interval '6 days'),
-- BR-005: an address with 2 live unconfirmed requests, 1 whose link expired and 1 confirmed: still below the limit
       (900311, 'Paaskamp KSA', current_date + 60, current_date + 62, 'Kampplaats Mol', 'Eva Even',
        'eva.even@example.test', 'Public', 'Unconfirmed', 'uc001-eva-1', now() - interval '1 day',
        now() - interval '1 day'),
       (900312, 'Zomerkamp KSA', current_date + 90, current_date + 95, 'Kampplaats Mol', 'Eva Even',
        'eva.even@example.test', 'Public', 'Unconfirmed', 'uc001-eva-2', now() - interval '3 days',
        now() - interval '3 days'),
       (900313, 'Winterkamp KSA', current_date + 30, current_date + 32, 'Kampplaats Mol', 'Eva Even',
        'eva.even@example.test', 'Public', 'Unconfirmed', 'uc001-eva-3', now() - interval '8 days',
        now() - interval '8 days')
ON CONFLICT DO NOTHING;

INSERT INTO activity_registration_request (id, activity_name, planned_start_date, planned_end_date, location,
                                           proposed_supervisor_name, contact_email, source, status,
                                           confirmation_token_hash, confirmation_sent_at, confirmed_at,
                                           submitted_at)
VALUES (900314, 'Kerstkamp KSA', current_date + 40, current_date + 42, 'Kampplaats Mol', 'Eva Even',
        'eva.even@example.test', 'Public', 'Pending', 'uc001-eva-4', now() - interval '4 days',
        now() - interval '3 days', now() - interval '4 days')
ON CONFLICT DO NOTHING;
