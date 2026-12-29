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

    public static final String COMPLETED_ELSEWHERE = "Completed Elsewhere";

    private NotificationType() {
    }
}
