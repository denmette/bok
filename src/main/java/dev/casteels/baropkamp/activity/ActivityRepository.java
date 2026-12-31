package dev.casteels.baropkamp.activity;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;
import org.jooq.Records;
import org.springframework.stereotype.Repository;
import static dev.casteels.baropkamp.db.Tables.ACTIVITY;

/**
 * Creates Activities and stores their settings.
 */
@Repository
public class ActivityRepository {

    // UC-003 BR-003: A new Activity starts in Europe/Brussels (C-022), with Bar Sessions of 90 minutes (FR-012),
    // one unit of a Product per Sale (UC-005 BR-004) and the End-of-Activity Policy Refund.
    static final String DEFAULT_TIME_ZONE = "Europe/Brussels";
    static final int DEFAULT_BAR_SESSION_DURATION_MINUTES = 90;
    static final boolean DEFAULT_MULTIPLE_UNITS_ALLOWED = false;
    static final String DEFAULT_END_OF_ACTIVITY_POLICY = "Refund";

    private static final List<String> APPOINTABLE = List.of(ActivityStatus.PREPARATION, ActivityStatus.ACTIVE,
            ActivityStatus.COMPLETED, ActivityStatus.INTERRUPTED);

    private final DSLContext ctx;

    public ActivityRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /**
     * Inserts an Activity in status Preparation with the settings of a new Activity.
     * @param publicId the random public id that names the Activity outside the server (ADR-005)
     * @param registrationRequestId the approved request it is created from, or null when created directly
     * @return the id of the new Activity
     */
    public long insertPreparation(UUID publicId, String name, String location, LocalDate plannedStartDate,
            LocalDate plannedEndDate, Long registrationRequestId, OffsetDateTime createdAt) {
        return ctx.insertInto(ACTIVITY)
                .set(ACTIVITY.PUBLIC_ID, publicId)
                .set(ACTIVITY.REGISTRATION_REQUEST_ID, registrationRequestId)
                .set(ACTIVITY.NAME, name)
                .set(ACTIVITY.LOCATION, location)
                .set(ACTIVITY.PLANNED_START_DATE, plannedStartDate)
                .set(ACTIVITY.PLANNED_END_DATE, plannedEndDate)
                // UC-003 BR-003: Settings of a new Activity.
                .set(ACTIVITY.TIME_ZONE, DEFAULT_TIME_ZONE)
                .set(ACTIVITY.STATUS, ActivityStatus.PREPARATION)
                .set(ACTIVITY.BAR_SESSION_DURATION_MINUTES, DEFAULT_BAR_SESSION_DURATION_MINUTES)
                .set(ACTIVITY.MULTIPLE_UNITS_ALLOWED, DEFAULT_MULTIPLE_UNITS_ALLOWED)
                .set(ACTIVITY.END_OF_ACTIVITY_POLICY, DEFAULT_END_OF_ACTIVITY_POLICY)
                .set(ACTIVITY.STOPPED_AUTOMATICALLY, false)
                .set(ACTIVITY.EXTENSIONS_USED, 0)
                .set(ACTIVITY.CREATED_AT, createdAt)
                .returning(ACTIVITY.ID)
                .fetchSingle(ACTIVITY.ID);
    }

    /** UC-004 precondition: the Activities in status Preparation, Active, Completed or Interrupted, by name. */
    public List<ActivityOption> findAppointable() {
        return ctx.select(ACTIVITY.ID, ACTIVITY.PUBLIC_ID, ACTIVITY.NAME, ACTIVITY.STATUS)
                .from(ACTIVITY)
                .where(ACTIVITY.STATUS.in(APPOINTABLE))
                .orderBy(ACTIVITY.NAME, ACTIVITY.ID)
                .fetch(Records.mapping(ActivityOption::new));
    }

    public Optional<ActivityOption> findAppointable(long id) {
        return ctx.select(ACTIVITY.ID, ACTIVITY.PUBLIC_ID, ACTIVITY.NAME, ACTIVITY.STATUS)
                .from(ACTIVITY)
                .where(ACTIVITY.ID.eq(id))
                .and(ACTIVITY.STATUS.in(APPOINTABLE))
                .fetchOptional(Records.mapping(ActivityOption::new));
    }

    /** UC-005 step 2: the settings of the Activity and its status. */
    public Optional<StoredActivitySettings> findSettings(long id) {
        return ctx.select(ACTIVITY.STATUS, ACTIVITY.BAR_SESSION_DURATION_MINUTES, ACTIVITY.MULTIPLE_UNITS_ALLOWED,
                        ACTIVITY.END_OF_ACTIVITY_POLICY, ACTIVITY.TIME_ZONE)
                .from(ACTIVITY)
                .where(ACTIVITY.ID.eq(id))
                .fetchOptional(record -> new StoredActivitySettings(record.value1(), new ActivitySettings(
                        record.value2(), record.value3(), EndOfActivityPolicy.of(record.value4()), record.value5())));
    }

    /**
     * UC-005 step 5: stores all settings in one statement, only while the status still allows them.
     * @return false when the status no longer allows the change, and nothing was stored
     */
    public boolean updateSettings(long id, ActivitySettings settings) {
        return ctx.update(ACTIVITY)
                .set(ACTIVITY.BAR_SESSION_DURATION_MINUTES, settings.barSessionDurationMinutes())
                .set(ACTIVITY.MULTIPLE_UNITS_ALLOWED, settings.multipleUnitsAllowed())
                .set(ACTIVITY.END_OF_ACTIVITY_POLICY, settings.endOfActivityPolicy().value())
                .set(ACTIVITY.TIME_ZONE, settings.timeZone())
                .where(ACTIVITY.ID.eq(id))
                // UC-005 BR-006: changeable in status Preparation or Active only
                .and(ACTIVITY.STATUS.in(ActivityStatus.PREPARATION, ActivityStatus.ACTIVE))
                // UC-005 BR-005: another time zone in status Preparation only
                .and(ACTIVITY.TIME_ZONE.eq(settings.timeZone()).or(ACTIVITY.STATUS.eq(ActivityStatus.PREPARATION)))
                .execute() == 1;
    }

    public Optional<String> findName(long id) {
        return ctx.select(ACTIVITY.NAME).from(ACTIVITY).where(ACTIVITY.ID.eq(id)).fetchOptional(ACTIVITY.NAME);
    }
}
