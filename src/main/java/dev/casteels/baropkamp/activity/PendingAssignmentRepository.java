package dev.casteels.baropkamp.activity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import static dev.casteels.baropkamp.db.Tables.PENDING_ASSIGNMENT;

/**
 * Roles in Activities recorded for an email address and not yet claimed.
 */
@Repository
public class PendingAssignmentRepository {

    private final DSLContext ctx;

    public PendingAssignmentRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    public List<PendingAssignment> findByEmail(String email) {
        return ctx.select(PENDING_ASSIGNMENT.ID, PENDING_ASSIGNMENT.ACTIVITY_ID, PENDING_ASSIGNMENT.ROLE,
                        PENDING_ASSIGNMENT.FORMER_PRIMARY_KEEPS_MEMBER, PENDING_ASSIGNMENT.CREATED_BY_ID)
                .from(PENDING_ASSIGNMENT)
                // UC-008 BR-003: A Pending Assignment is linked to its email address, ignoring case.
                .where(PENDING_ASSIGNMENT.EMAIL.equalIgnoreCase(email))
                .orderBy(PENDING_ASSIGNMENT.ID)
                .fetch(record -> new PendingAssignment(record.value1(), record.value2(),
                        ActivityRoleType.of(record.value3()), Boolean.TRUE.equals(record.value4()), record.value5()));
    }

    public void delete(long id) {
        ctx.deleteFrom(PENDING_ASSIGNMENT).where(PENDING_ASSIGNMENT.ID.eq(id)).execute();
    }

    /** @return the email addresses whose Pending Assignment was withdrawn */
    // UC-004 BR-006: the latest appointment withdraws the pending Primary Supervisor of another email address
    public List<String> deleteOtherPrimarySupervisors(long activityId, String email) {
        return ctx.deleteFrom(PENDING_ASSIGNMENT)
                .where(PENDING_ASSIGNMENT.ACTIVITY_ID.eq(activityId))
                .and(PENDING_ASSIGNMENT.ROLE.eq(ActivityRoleType.PRIMARY_SUPERVISOR.value()))
                .and(PENDING_ASSIGNMENT.EMAIL.notEqualIgnoreCase(email))
                .returningResult(PENDING_ASSIGNMENT.EMAIL)
                .fetch(PENDING_ASSIGNMENT.EMAIL);
    }

    /** The unclaimed Pending Assignment of an email address in an Activity, ignoring case. */
    public Optional<PendingAssignment> find(long activityId, String email) {
        return ctx.select(PENDING_ASSIGNMENT.ID, PENDING_ASSIGNMENT.ACTIVITY_ID, PENDING_ASSIGNMENT.ROLE,
                        PENDING_ASSIGNMENT.FORMER_PRIMARY_KEEPS_MEMBER, PENDING_ASSIGNMENT.CREATED_BY_ID)
                .from(PENDING_ASSIGNMENT)
                .where(PENDING_ASSIGNMENT.ACTIVITY_ID.eq(activityId))
                .and(PENDING_ASSIGNMENT.EMAIL.equalIgnoreCase(email))
                .fetchOptional(record -> new PendingAssignment(record.value1(), record.value2(),
                        ActivityRoleType.of(record.value3()), Boolean.TRUE.equals(record.value4()), record.value5()));
    }

    /** Records a Pending Assignment as Primary Supervisor with the remaining access of a replaced one. */
    public long insertPrimarySupervisor(long activityId, String email, Boolean formerPrimaryKeepsMember,
            long createdById, OffsetDateTime createdAt) {
        return ctx.insertInto(PENDING_ASSIGNMENT)
                .set(PENDING_ASSIGNMENT.ACTIVITY_ID, activityId)
                .set(PENDING_ASSIGNMENT.EMAIL, email)
                .set(PENDING_ASSIGNMENT.ROLE, ActivityRoleType.PRIMARY_SUPERVISOR.value())
                .set(PENDING_ASSIGNMENT.FORMER_PRIMARY_KEEPS_MEMBER, formerPrimaryKeepsMember)
                .set(PENDING_ASSIGNMENT.CREATED_AT, createdAt)
                .set(PENDING_ASSIGNMENT.CREATED_BY_ID, createdById)
                .returning(PENDING_ASSIGNMENT.ID)
                .fetchSingle(PENDING_ASSIGNMENT.ID);
    }

    /** Makes an existing Pending Assignment the Pending Assignment as Primary Supervisor. */
    public void promoteToPrimarySupervisor(long id, Boolean formerPrimaryKeepsMember) {
        ctx.update(PENDING_ASSIGNMENT)
                .set(PENDING_ASSIGNMENT.ROLE, ActivityRoleType.PRIMARY_SUPERVISOR.value())
                .set(PENDING_ASSIGNMENT.FORMER_PRIMARY_KEEPS_MEMBER, formerPrimaryKeepsMember)
                .where(PENDING_ASSIGNMENT.ID.eq(id))
                .execute();
    }
}
