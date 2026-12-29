package dev.casteels.baropkamp.booking;

import static dev.casteels.baropkamp.db.Tables.ACTIVITY_REGISTRATION_REQUEST;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.jooq.Record10;
import org.jooq.Records;
import org.jooq.SelectConditionStep;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

/**
 * Reads and writes Activity Registration Requests.
 */
@Repository
public class ActivityRegistrationRequestRepository {

    private static final String UNCONFIRMED = "Unconfirmed";
    private static final String PENDING = "Pending";
    private static final String APPLICATION = "Application";
    static final String APPROVED = "Approved";
    static final String REJECTED = "Rejected";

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
     * Inserts a request as unconfirmed, with the hash of its confirmation link; requesterId is null for a
     * public request and the Requester for a request submitted in the application.
     * @return the id of the new request
     */
    public long insertUnconfirmed(SubmitActivityRegistrationRequest request, Long requesterId, String tokenHash,
            OffsetDateTime confirmationSentAt, OffsetDateTime submittedAt) {
        return ctx.insertInto(ACTIVITY_REGISTRATION_REQUEST)
                .set(ACTIVITY_REGISTRATION_REQUEST.ACTIVITY_NAME, request.activityName())
                .set(ACTIVITY_REGISTRATION_REQUEST.PLANNED_START_DATE, request.plannedStartDate())
                .set(ACTIVITY_REGISTRATION_REQUEST.PLANNED_END_DATE, request.plannedEndDate())
                .set(ACTIVITY_REGISTRATION_REQUEST.LOCATION, request.location())
                .set(ACTIVITY_REGISTRATION_REQUEST.PROPOSED_SUPERVISOR_NAME, request.proposedSupervisorName())
                .set(ACTIVITY_REGISTRATION_REQUEST.CONTACT_EMAIL, request.contactEmail())
                .set(ACTIVITY_REGISTRATION_REQUEST.SOURCE, source(requesterId))
                .set(ACTIVITY_REGISTRATION_REQUEST.REQUESTER_ID, requesterId)
                .set(ACTIVITY_REGISTRATION_REQUEST.STATUS, UNCONFIRMED)
                .set(ACTIVITY_REGISTRATION_REQUEST.CONFIRMATION_TOKEN_HASH, tokenHash)
                .set(ACTIVITY_REGISTRATION_REQUEST.CONFIRMATION_SENT_AT, confirmationSentAt)
                .set(ACTIVITY_REGISTRATION_REQUEST.SUBMITTED_AT, submittedAt)
                .returning(ACTIVITY_REGISTRATION_REQUEST.ID)
                .fetchSingle(ACTIVITY_REGISTRATION_REQUEST.ID);
    }

    /**
     * Stores a request submitted in the application as pending at once, without a confirmation link.
     * @return the id of the new request
     */
    public long insertPendingInApplication(SubmitActivityRegistrationRequest request, long requesterId,
            OffsetDateTime submittedAt) {
        return ctx.insertInto(ACTIVITY_REGISTRATION_REQUEST)
                .set(ACTIVITY_REGISTRATION_REQUEST.ACTIVITY_NAME, request.activityName())
                .set(ACTIVITY_REGISTRATION_REQUEST.PLANNED_START_DATE, request.plannedStartDate())
                .set(ACTIVITY_REGISTRATION_REQUEST.PLANNED_END_DATE, request.plannedEndDate())
                .set(ACTIVITY_REGISTRATION_REQUEST.LOCATION, request.location())
                .set(ACTIVITY_REGISTRATION_REQUEST.PROPOSED_SUPERVISOR_NAME, request.proposedSupervisorName())
                .set(ACTIVITY_REGISTRATION_REQUEST.CONTACT_EMAIL, request.contactEmail())
                .set(ACTIVITY_REGISTRATION_REQUEST.SOURCE, APPLICATION)
                .set(ACTIVITY_REGISTRATION_REQUEST.REQUESTER_ID, requesterId)
                .set(ACTIVITY_REGISTRATION_REQUEST.STATUS, PENDING)
                .set(ACTIVITY_REGISTRATION_REQUEST.SUBMITTED_AT, submittedAt)
                .returning(ACTIVITY_REGISTRATION_REQUEST.ID)
                .fetchSingle(ACTIVITY_REGISTRATION_REQUEST.ID);
    }

    /** A request with a Requester was submitted in the application, one without on the public website. */
    private static String source(Long requesterId) {
        return requesterId == null ? "Public" : APPLICATION;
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

    /**
     * Every pending request, public and in the application alike, the longest waiting first.
     */
    public List<PendingActivityRegistrationRequest> findPending() {
        return selectPending().orderBy(ACTIVITY_REGISTRATION_REQUEST.SUBMITTED_AT, ACTIVITY_REGISTRATION_REQUEST.ID)
                .fetch(Records.mapping(PendingActivityRegistrationRequest::new));
    }

    /**
     * The request, when it is still pending.
     */
    public Optional<PendingActivityRegistrationRequest> findPending(long id) {
        return selectPending().and(ACTIVITY_REGISTRATION_REQUEST.ID.eq(id))
                .fetchOptional(Records.mapping(PendingActivityRegistrationRequest::new));
    }

    private SelectConditionStep<Record10<Long, String, LocalDate, LocalDate, String, String, String, String, Long,
            OffsetDateTime>> selectPending() {
        return ctx.select(ACTIVITY_REGISTRATION_REQUEST.ID, ACTIVITY_REGISTRATION_REQUEST.ACTIVITY_NAME,
                        ACTIVITY_REGISTRATION_REQUEST.PLANNED_START_DATE, ACTIVITY_REGISTRATION_REQUEST.PLANNED_END_DATE,
                        ACTIVITY_REGISTRATION_REQUEST.LOCATION, ACTIVITY_REGISTRATION_REQUEST.PROPOSED_SUPERVISOR_NAME,
                        ACTIVITY_REGISTRATION_REQUEST.CONTACT_EMAIL, ACTIVITY_REGISTRATION_REQUEST.SOURCE,
                        ACTIVITY_REGISTRATION_REQUEST.REQUESTER_ID, ACTIVITY_REGISTRATION_REQUEST.SUBMITTED_AT)
                .from(ACTIVITY_REGISTRATION_REQUEST)
                .where(ACTIVITY_REGISTRATION_REQUEST.STATUS.eq(PENDING));
    }

    /**
     * Records the decision on a pending request.
     * @param status {@link #APPROVED} or {@link #REJECTED}
     * @return whether the request was still pending
     */
    public boolean decide(long id, String status, String explanation, long decidedById, OffsetDateTime decidedAt) {
        // UC-002 BR-003: A request is decided once; only a pending request takes a decision.
        return ctx.update(ACTIVITY_REGISTRATION_REQUEST)
                .set(ACTIVITY_REGISTRATION_REQUEST.STATUS, status)
                .set(ACTIVITY_REGISTRATION_REQUEST.DECISION_EXPLANATION, explanation)
                .set(ACTIVITY_REGISTRATION_REQUEST.DECIDED_BY_ID, decidedById)
                .set(ACTIVITY_REGISTRATION_REQUEST.DECIDED_AT, decidedAt)
                .where(ACTIVITY_REGISTRATION_REQUEST.ID.eq(id))
                .and(ACTIVITY_REGISTRATION_REQUEST.STATUS.eq(PENDING))
                .execute() == 1;
    }
}
