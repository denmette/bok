package dev.casteels.baropkamp.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * UC-004 step 3: the person the Platform Host appoints as Primary Supervisor of an Activity, and for A4 the
 * remaining access of the current Primary Supervisor: true for Member, false for no access, null without one.
 */
public record AppointPrimarySupervisor(
        long activityId,
        @NotBlank @Size(max = 100) String name,
        // UC-004 A5: An invalid email address is refused.
        @NotBlank @Email @Size(max = 254) String email,
        Boolean formerKeepsMember) {
}
