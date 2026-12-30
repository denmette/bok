-- The device the email change was requested from, named in the change notification once the link is opened
-- (UC-048 BR-003). A request kept before this column existed gets the name of an unknown device (UC-011 BR-007).

ALTER TABLE email_change_request
    ADD COLUMN device_description VARCHAR(100) NOT NULL
        DEFAULT 'onbekende browser op onbekend besturingssysteem';
ALTER TABLE email_change_request ALTER COLUMN device_description DROP DEFAULT;
