package dev.casteels.baropkamp.audit;

/**
 * Kind of event in the Security Audit Log, stored with the value the entity model names.
 */
public enum SecurityAuditEventType {

    SIGN_IN("Sign-in"),
    FAILED_SIGN_IN("Failed Sign-in"),
    ACCOUNT_CREATED("Account Created"),
    PASSWORD_CHANGED("Password Changed"),
    ROLE_CHANGE("Role Change"),
    PENDING_ASSIGNMENT("Pending Assignment"),
    ASSIGNMENT_WITHDRAWN("Assignment Withdrawn"),
    ACCOUNT_DISABLED("Account Disabled"),
    ACCOUNT_RESTORED("Account Restored"),
    ACCOUNT_DELETED("Account Deleted"),
    ACCESS_REMOVED("Access Removed"),
    ERASURE("Erasure");

    private final String value;

    SecurityAuditEventType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}
