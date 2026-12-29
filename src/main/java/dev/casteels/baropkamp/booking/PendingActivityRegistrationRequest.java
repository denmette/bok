package dev.casteels.baropkamp.booking;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * UC-002 steps 2 and 4: an Activity Registration Request that waits for a decision, with its details.
 * @param requesterId the User Account of a Requester who submitted in the application, or null
 */
public record PendingActivityRegistrationRequest(long id, String activityName, LocalDate plannedStartDate,
        LocalDate plannedEndDate, String location, String proposedSupervisorName, String contactEmail,
        String source, Long requesterId, OffsetDateTime submittedAt) {
}
