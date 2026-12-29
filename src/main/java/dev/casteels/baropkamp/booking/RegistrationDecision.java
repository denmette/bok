package dev.casteels.baropkamp.booking;

/**
 * UC-002: the outcome of a decision on an Activity Registration Request.
 * @param activityId the Activity created for an approved request, or null for a rejected one
 * @param emailSent whether the Email Service accepted the decision email (UC-002 A4)
 */
public record RegistrationDecision(boolean approved, String activityName, Long activityId, String contactEmail,
        boolean emailSent) {
}
