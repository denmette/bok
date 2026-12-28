package dev.casteels.baropkamp.activity;

import static dev.casteels.baropkamp.db.Tables.PENDING_ASSIGNMENT;

import java.util.List;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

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
}
