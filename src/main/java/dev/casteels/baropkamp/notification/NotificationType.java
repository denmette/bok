package dev.casteels.baropkamp.notification;

/**
 * Kinds of notification, stored in notification_type.
 */
public final class NotificationType {

    /** The open group that an Activity has no Primary Supervisor (UC-040 BR-008). */
    public static final String NO_PRIMARY_SUPERVISOR = "No Primary Supervisor";

    /** The report that password sign-in for a User Account was blocked (UC-011 A7). */
    public static final String SIGN_IN_BLOCKED = "Sign-in Blocked";

    /** The decision on the Requester's Activity Registration Request (UC-002 step 7). */
    public static final String REGISTRATION_DECISION = "Registration Decision";

    /** The notice that a former Primary Supervisor lost all access to an Activity (UC-004 BR-003). */
    public static final String ACCESS_REMOVED = "Access Removed";
    /** The notice to the new Primary Supervisor of an Activity (UC-004 step 6). */
    public static final String PRIMARY_SUPERVISOR_APPOINTED = "Primary Supervisor Appointed";
    /** The notice that a role waits for a disabled User Account to be restored (UC-004 A3, FR-113). */
    public static final String ASSIGNMENT_TO_DISABLED_ACCOUNT = "Assignment To Disabled Account";
    public static final String COMPLETED_ELSEWHERE = "Completed Elsewhere";

    private NotificationType() {
    }
}
