package dev.casteels.baropkamp.audit;

import static dev.casteels.baropkamp.db.Tables.SECURITY_AUDIT_LOG_ENTRY;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

/**
 * Appends entries to the Security Audit Log; entries are never changed.
 */
@Repository
public class SecurityAuditLogRepository {

    private final DSLContext ctx;

    public SecurityAuditLogRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    public void insert(SecurityAuditLogEntry entry) {
        ctx.insertInto(SECURITY_AUDIT_LOG_ENTRY)
                .set(SECURITY_AUDIT_LOG_ENTRY.EVENT_TYPE, entry.eventType().value())
                .set(SECURITY_AUDIT_LOG_ENTRY.USER_ACCOUNT_ID, entry.userAccountId())
                .set(SECURITY_AUDIT_LOG_ENTRY.ACTOR_ID, entry.actorId())
                .set(SECURITY_AUDIT_LOG_ENTRY.ACTIVITY_ID, entry.activityId())
                .set(SECURITY_AUDIT_LOG_ENTRY.SUBJECT_EMAIL, entry.subjectEmail())
                .set(SECURITY_AUDIT_LOG_ENTRY.REASON, entry.reason())
                .set(SECURITY_AUDIT_LOG_ENTRY.DETAILS, entry.details())
                .set(SECURITY_AUDIT_LOG_ENTRY.OCCURRED_AT, entry.occurredAt())
                .execute();
    }
}
