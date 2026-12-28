-- UC-009 BR-004: the expiry is counted from the moment the email is handed to the Email Service.
-- PostgreSQL rewrites invitation_expires_at_ck to the new column name.
ALTER TABLE invitation RENAME COLUMN sent_at TO handover_at;
