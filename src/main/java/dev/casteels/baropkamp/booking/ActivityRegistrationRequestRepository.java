package dev.casteels.baropkamp.booking;

import static dev.casteels.baropkamp.db.Tables.ACTIVITY_REGISTRATION_REQUEST;

import java.time.OffsetDateTime;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

/**
 * Reads and writes Activity Registration Requests.
 */
@Repository
public class ActivityRegistrationRequestRepository {

    private static final String UNCONFIRMED = "Unconfirmed";
    private static final String PENDING = "Pending";

    private final DSLContext ctx;

    public ActivityRegistrationRequestRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /**
     * Holds back other submissions for the same contact email address until the transaction ends, so the
     * limit of UC-001 BR-005 holds under concurrent submissions.
     */
    public void lock(String contactEmail) {
        ctx.select(DSL.function("pg_advisory_xact_lock", Object.class,
                DSL.function("hashtext", Integer.class, DSL.val("activity-registration-request:" + contactEmail.toLowerCase()))))
                .fetch();
    }

    /**
     * Counts the unconfirmed requests of a contact email address whose confirmation link was sent after
     * sentAfter, ignoring upper and lower case.
     */
    public int countUnconfirmedSentAfter(String contactEmail, OffsetDateTime sentAfter) {
        // UC-001 BR-005: Only unconfirmed requests whose link has not expired yet count.
        return ctx.fetchCount(ACTIVITY_REGISTRATION_REQUEST,
                DSL.lower(ACTIVITY_REGISTRATION_REQUEST.CONTACT_EMAIL).eq(contactEmail.toLowerCase())
                        .and(ACTIVITY_REGISTRATION_REQUEST.STATUS.eq(UNCONFIRMED))
                        .and(ACTIVITY_REGISTRATION_REQUEST.CONFIRMATION_SENT_AT.gt(sentAfter)));
    }

    /**
     * Inserts a public request as unconfirmed, with the hash of its confirmation link.
     * @return the id of the new request
     */
    public long insertUnconfirmedPublic(SubmitActivityRegistrationRequest request, String tokenHash,
            OffsetDateTime confirmationSentAt, OffsetDateTime submittedAt) {
        return ctx.insertInto(ACTIVITY_REGISTRATION_REQUEST)
                .set(ACTIVITY_REGISTRATION_REQUEST.ACTIVITY_NAME, request.activityName())
                .set(ACTIVITY_REGISTRATION_REQUEST.PLANNED_START_DATE, request.plannedStartDate())
                .set(ACTIVITY_REGISTRATION_REQUEST.PLANNED_END_DATE, request.plannedEndDate())
                .set(ACTIVITY_REGISTRATION_REQUEST.LOCATION, request.location())
                .set(ACTIVITY_REGISTRATION_REQUEST.PROPOSED_SUPERVISOR_NAME, request.proposedSupervisorName())
                .set(ACTIVITY_REGISTRATION_REQUEST.CONTACT_EMAIL, request.contactEmail())
                .set(ACTIVITY_REGISTRATION_REQUEST.SOURCE, "Public")
                .set(ACTIVITY_REGISTRATION_REQUEST.STATUS, UNCONFIRMED)
                .set(ACTIVITY_REGISTRATION_REQUEST.CONFIRMATION_TOKEN_HASH, tokenHash)
                .set(ACTIVITY_REGISTRATION_REQUEST.CONFIRMATION_SENT_AT, confirmationSentAt)
                .set(ACTIVITY_REGISTRATION_REQUEST.SUBMITTED_AT, submittedAt)
                .returning(ACTIVITY_REGISTRATION_REQUEST.ID)
                .fetchSingle(ACTIVITY_REGISTRATION_REQUEST.ID);
    }

    /**
     * Marks the unconfirmed request of a confirmation link as pending, when its link was sent after
     * sentAfter.
     * @return whether a request was confirmed
     */
    public boolean confirm(String tokenHash, OffsetDateTime sentAfter, OffsetDateTime confirmedAt) {
        // UC-001 BR-003: The link is valid only before its expiry moment, and only once.
        return ctx.update(ACTIVITY_REGISTRATION_REQUEST)
                .set(ACTIVITY_REGISTRATION_REQUEST.STATUS, PENDING)
                .set(ACTIVITY_REGISTRATION_REQUEST.CONFIRMED_AT, confirmedAt)
                .where(ACTIVITY_REGISTRATION_REQUEST.CONFIRMATION_TOKEN_HASH.eq(tokenHash))
                .and(ACTIVITY_REGISTRATION_REQUEST.STATUS.eq(UNCONFIRMED))
                .and(ACTIVITY_REGISTRATION_REQUEST.CONFIRMATION_SENT_AT.gt(sentAfter))
                .execute() == 1;
    }
}
