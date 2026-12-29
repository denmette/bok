package dev.casteels.baropkamp.activity;

import static dev.casteels.baropkamp.db.Tables.ACTIVITY;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

/**
 * Creates Activities.
 */
@Repository
public class ActivityRepository {

    /** C-022: the time zone of a new Activity in the MVP. */
    static final String DEFAULT_TIME_ZONE = "Europe/Brussels";
    /** FR-012, UC-005 BR-001: the Bar Session duration of a new Activity. */
    static final int DEFAULT_BAR_SESSION_DURATION_MINUTES = 90;
    /** OQ-166, until answered: several units of one Product per Sale are not allowed. */
    static final boolean DEFAULT_MULTIPLE_UNITS_ALLOWED = false;
    /** OQ-167, until answered: remaining balance is refunded. */
    static final String DEFAULT_END_OF_ACTIVITY_POLICY = "Refund";

    private final DSLContext ctx;

    public ActivityRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /**
     * Inserts an Activity in status Preparation with the settings of a new Activity.
     * @param registrationRequestId the approved request it is created from, or null when created directly
     * @return the id of the new Activity
     */
    public long insertPreparation(String name, String location, LocalDate plannedStartDate,
            LocalDate plannedEndDate, Long registrationRequestId, OffsetDateTime createdAt) {
        return ctx.insertInto(ACTIVITY)
                .set(ACTIVITY.REGISTRATION_REQUEST_ID, registrationRequestId)
                .set(ACTIVITY.NAME, name)
                .set(ACTIVITY.LOCATION, location)
                .set(ACTIVITY.PLANNED_START_DATE, plannedStartDate)
                .set(ACTIVITY.PLANNED_END_DATE, plannedEndDate)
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
}
