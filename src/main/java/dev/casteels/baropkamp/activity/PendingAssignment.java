package dev.casteels.baropkamp.activity;

/**
 * A role in an Activity waiting for its email address to sign in.
 */
public record PendingAssignment(long id, long activityId, ActivityRoleType role, boolean formerPrimaryKeepsMember,
        long createdById) {
}
