package dev.casteels.baropkamp.booking;

import java.util.UUID;

/**
 * UC-002: the outcome of a decision on an Activity Registration Request.
 * @param activityPublicId the public id of the Activity created for an approved request, or null for a rejected one
 * @param emailSent whether the Email Service accepted the decision email (UC-002 A4)
 */
public record RegistrationDecision(boolean approved, String activityName, UUID activityPublicId, String contactEmail,
        boolean emailSent) {
}
