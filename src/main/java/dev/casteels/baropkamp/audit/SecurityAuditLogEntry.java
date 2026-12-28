package dev.casteels.baropkamp.audit;

import java.time.OffsetDateTime;

/**
 * A new entry of the Security Audit Log; optional fields are null when the event has none.
 */
public record SecurityAuditLogEntry(SecurityAuditEventType eventType, Long userAccountId, Long actorId,
        Long activityId, String subjectEmail, String reason, String details, OffsetDateTime occurredAt) {
}
