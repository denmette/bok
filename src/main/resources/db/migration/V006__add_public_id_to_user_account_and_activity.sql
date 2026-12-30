-- ADR-005: the random public id (UUID v4) that names a User Account or an Activity outside the server; the sequence
-- id never leaves it. The application creates the value; rows that exist get one here.

ALTER TABLE user_account ADD COLUMN public_id UUID;
UPDATE user_account SET public_id = gen_random_uuid();
ALTER TABLE user_account
    ALTER COLUMN public_id SET NOT NULL,
    ADD CONSTRAINT user_account_public_id_uk UNIQUE (public_id);

ALTER TABLE activity ADD COLUMN public_id UUID;
UPDATE activity SET public_id = gen_random_uuid();
ALTER TABLE activity
    ALTER COLUMN public_id SET NOT NULL,
    ADD CONSTRAINT activity_public_id_uk UNIQUE (public_id);
