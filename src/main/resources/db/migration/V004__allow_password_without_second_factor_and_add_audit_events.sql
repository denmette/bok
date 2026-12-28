-- NFR-013: a password sign-in method may have no Second Factor; a Platform Host always has one (UC-010 BR-002),
-- which the use cases that create a password enforce.
ALTER TABLE sign_in_method DROP CONSTRAINT sign_in_method_password_ck;
ALTER TABLE sign_in_method
    ADD CONSTRAINT sign_in_method_password_ck CHECK (method_type <> 'Password' OR credential IS NOT NULL);

-- The event types of the entity model, with Platform Bootstrap Completed (UC-000) and Second Factor Set Up (UC-046).
ALTER TABLE security_audit_log_entry DROP CONSTRAINT security_audit_log_entry_event_type_ck;
ALTER TABLE security_audit_log_entry
    ADD CONSTRAINT security_audit_log_entry_event_type_ck CHECK (event_type IN (
        'Sign-in', 'Failed Sign-in', 'Account Created', 'Password Changed', 'Role Change',
        'Pending Assignment', 'Assignment Withdrawn', 'Account Disabled', 'Account Restored',
        'Account Deleted', 'Access Removed', 'Erasure', 'Platform Bootstrap Completed', 'Second Factor Set Up'));
