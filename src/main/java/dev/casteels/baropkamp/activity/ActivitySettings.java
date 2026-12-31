package dev.casteels.baropkamp.activity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * UC-005 step 2: the general bar settings of an Activity.
 * @param barSessionDurationMinutes UC-005 A2: a whole number of minutes greater than zero
 * @param timeZone UC-005 A3: an IANA time zone name of at most 50 characters
 */
public record ActivitySettings(
        @NotNull @Min(1) Integer barSessionDurationMinutes,
        boolean multipleUnitsAllowed,
        @NotNull EndOfActivityPolicy endOfActivityPolicy,
        @NotBlank @Size(max = 50) String timeZone) {
}
