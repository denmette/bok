package dev.casteels.baropkamp.activity;

import jakarta.validation.Valid;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

/**
 * Activities: creating them, directly (UC-003) or from an approved request (UC-002).
 */
@Service
@Validated
@Transactional(readOnly = true)
public class ActivityService {

    private static final ZoneId PLATFORM_ZONE = ZoneId.of("Europe/Brussels");

    private final ActivityRepository repository;
    private final Clock clock;

    public ActivityService(ActivityRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /**
     * The date of today in the time zone of the platform, against which the planned start date is checked.
     */
    public LocalDate today() {
        return LocalDate.now(clock.withZone(PLATFORM_ZONE));
    }

    /**
     * UC-003 steps 3–5: creates an Activity in status Preparation; A1 for missing or invalid details.
     * @throws InvalidActivityDatesException A1, when the dates break UC-001 BR-002
     */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    @Transactional
    public CreatedActivity create(@Valid CreateActivity details) {
        CreateActivity activity = details.stripped();
        // UC-003 BR-001: The dates follow UC-001 BR-002.
        if (activity.plannedStartDate().isBefore(today())) {
            throw new InvalidActivityDatesException("The planned start date lies in the past");
        }
        if (activity.plannedEndDate().isBefore(activity.plannedStartDate())) {
            throw new InvalidActivityDatesException("The planned end date lies before the planned start date");
        }
        // UC-003 BR-002: The Activity is created without a Primary Supervisor and reaches no Supervisor yet.
        long id = repository.insertPreparation(activity.name(), activity.location(), activity.plannedStartDate(),
                activity.plannedEndDate(), null, OffsetDateTime.now(clock));
        return new CreatedActivity(id, activity.name());
    }

    /**
     * UC-002 step 6: creates the Activity of an approved request in status Preparation, from its details.
     */
    @Transactional
    public CreatedActivity createFromRequest(long registrationRequestId, String name, String location,
            LocalDate plannedStartDate, LocalDate plannedEndDate, OffsetDateTime createdAt) {
        // UC-002 BR-002: The Activity is created without a Primary Supervisor and reaches no Supervisor yet.
        long id = repository.insertPreparation(name, location, plannedStartDate, plannedEndDate,
                registrationRequestId, createdAt);
        return new CreatedActivity(id, name);
    }
}
