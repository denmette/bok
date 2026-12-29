package dev.casteels.baropkamp.audit;

import java.time.OffsetDateTime;

/**
 * A new entry of the Security Audit Log; optional fields are null when the event has none.
 */
public record SecurityAuditLogEntry(SecurityAuditEventType eventType, Long userAccountId, Long actorId,
        Long activityId, String subjectEmail, String reason, String details, OffsetDateTime occurredAt) {

    /** An event of a User Account, caused by an actor, in an Activity when it has one, with its details if any. */
    public static SecurityAuditLogEntry of(SecurityAuditEventType eventType, long userAccountId, Long actorId,
            Long activityId, String details, OffsetDateTime occurredAt) {
        return new SecurityAuditLogEntry(eventType, userAccountId, actorId, activityId, null, null, details,
                occurredAt);
    }
}
