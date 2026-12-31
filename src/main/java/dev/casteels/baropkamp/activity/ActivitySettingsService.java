package dev.casteels.baropkamp.activity;

import jakarta.validation.Valid;
import java.time.ZoneId;
import java.util.Set;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

/**
 * UC-005 Configure Activity Settings: the general bar settings a Supervisor sets for the Selected Activity.
 */
@Service
@Validated
@Transactional(readOnly = true)
public class ActivitySettingsService {

    private static final Set<ActivityRoleType> SUPERVISORS = Set.of(ActivityRoleType.PRIMARY_SUPERVISOR,
            ActivityRoleType.ASSISTANT_SUPERVISOR);

    private final ActivityRepository activityRepository;
    private final ActivityRoleRepository activityRoleRepository;

    public ActivitySettingsService(ActivityRepository activityRepository,
            ActivityRoleRepository activityRoleRepository) {
        this.activityRepository = activityRepository;
        this.activityRoleRepository = activityRoleRepository;
    }

    /**
     * UC-005 steps 1–2, A4: the settings of the Activity and whether they can still be changed.
     * @throws AccessDeniedException when the Staff User is no Supervisor of the Activity (NFR-015)
     */
    @PreAuthorize("hasRole('SUPERVISOR')")
    public StoredActivitySettings settings(long activityId, long staffUserId) {
        checkSupervisor(activityId, staffUserId);
        return activityRepository.findSettings(activityId).orElseThrow();
    }

    /**
     * UC-005 steps 3–5: stores all changed settings together, or none (BR-007).
     * @throws ActivityEndedException A4, OQ-240: the Activity ended (BR-006)
     * @throws TimeZoneLockedException A1: another time zone after status Preparation (BR-005)
     * @throws InvalidTimeZoneException A3: no IANA time zone name
     * @throws jakarta.validation.ConstraintViolationException A2, A3: the duration or time zone is invalid
     */
    @PreAuthorize("hasRole('SUPERVISOR')")
    @Transactional
    public void save(long activityId, long staffUserId, @Valid ActivitySettings settings) {
        checkSupervisor(activityId, staffUserId);
        // UC-005 A3: an IANA time zone name of at most 50 characters
        if (!ZoneId.getAvailableZoneIds().contains(settings.timeZone())) {
            throw new InvalidTimeZoneException();
        }
        StoredActivitySettings stored = activityRepository.findSettings(activityId).orElseThrow();
        // UC-005 BR-006: settings change in status Preparation or Active only
        if (!stored.changeable()) {
            throw new ActivityEndedException();
        }
        // UC-005 BR-005: a changed time zone is saved only in status Preparation
        if (!stored.timeZoneChangeable() && !stored.settings().timeZone().equals(settings.timeZone())) {
            throw new TimeZoneLockedException();
        }
        // UC-005 BR-007: all changed settings in one statement; a status changed meanwhile stores none
        if (!activityRepository.updateSettings(activityId, settings)) {
            throw activityRepository.findSettings(activityId).filter(StoredActivitySettings::changeable).isPresent()
                    ? new TimeZoneLockedException() : new ActivityEndedException();
        }
    }

    // NFR-015, UC-016 BR-001: only a Supervisor of this Activity reads or changes its settings
    private void checkSupervisor(long activityId, long staffUserId) {
        if (activityRoleRepository.findRole(activityId, staffUserId).filter(SUPERVISORS::contains).isEmpty()) {
            throw new AccessDeniedException("No Supervisor of Activity " + activityId);
        }
    }
}
