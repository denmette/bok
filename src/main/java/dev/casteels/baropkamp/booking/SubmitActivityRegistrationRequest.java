package dev.casteels.baropkamp.booking;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * UC-001 step 3: the details of an Activity Registration Request. It holds no Participant data.
 */
// UC-001 BR-001: The request asks for no data about Participants.
public record SubmitActivityRegistrationRequest(
        // UC-001 A2: Every detail is present and not too long.
        @NotBlank @Size(max = 100) String activityName,
        @NotNull LocalDate plannedStartDate,
        @NotNull LocalDate plannedEndDate,
        @NotBlank @Size(max = 200) String location,
        @NotBlank @Size(max = 100) String proposedSupervisorName,
        @NotBlank @Email @Size(max = 254) String contactEmail) {

    SubmitActivityRegistrationRequest stripped() {
        return new SubmitActivityRegistrationRequest(activityName.strip(), plannedStartDate, plannedEndDate,
                location.strip(), proposedSupervisorName.strip(), contactEmail.strip());
    }
}
