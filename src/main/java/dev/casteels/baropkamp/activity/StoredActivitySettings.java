package dev.casteels.baropkamp.activity;

/**
 * UC-005 step 2: the stored settings of an Activity with the status that decides whether they can be changed.
 */
public record StoredActivitySettings(String status, ActivitySettings settings) {

    /** UC-005 BR-006: the settings can be changed in status Preparation or Active only. */
    public boolean changeable() {
        return ActivityStatus.PREPARATION.equals(status) || ActivityStatus.ACTIVE.equals(status);
    }

    /** UC-005 BR-005: the time zone can be changed in status Preparation only. */
    public boolean timeZoneChangeable() {
        return ActivityStatus.PREPARATION.equals(status);
    }
}
