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
    ERASURE("Erasure"),
    PLATFORM_BOOTSTRAP_COMPLETED("Platform Bootstrap Completed"),
    SECOND_FACTOR_SET_UP("Second Factor Set Up"),
    SECOND_FACTOR_REMOVED("Second Factor Removed"),
    SIGN_IN_METHOD_ADDED("Sign-in Method Added"),
    SIGN_IN_METHOD_REMOVED("Sign-in Method Removed"),
    EMAIL_CHANGED("Email Changed"),
    RECOVERY_CODE_USED("Recovery Code Used"),
    RECOVERY_CODES_REPLACED("Recovery Codes Replaced"),
    SECOND_FACTOR_RESET("Second Factor Reset");

    private final String value;

    SecurityAuditEventType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}
