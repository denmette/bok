package dev.casteels.baropkamp.activity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * UC-003 step 3: the details of an Activity the Platform Host creates directly.
 */
public record CreateActivity(
        // UC-003 A1: Every detail is present and not too long.
        @NotBlank @Size(max = 100) String name,
        @NotNull LocalDate plannedStartDate,
        @NotNull LocalDate plannedEndDate,
        @NotBlank @Size(max = 200) String location) {

    CreateActivity stripped() {
        return new CreateActivity(name.strip(), plannedStartDate, plannedEndDate, location.strip());
    }
}
