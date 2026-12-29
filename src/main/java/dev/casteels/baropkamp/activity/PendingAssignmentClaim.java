package dev.casteels.baropkamp.activity;

import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import dev.casteels.baropkamp.notification.NotificationRepository;
import dev.casteels.baropkamp.notification.NotificationType;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * UC-011 BR-003: turns the Pending Assignments of an email address into roles when its User Account signs in.
 * Runs inside the sign-in transaction.
 */
@Component
public class PendingAssignmentClaim {

    private final PendingAssignmentRepository pendingAssignmentRepository;
    private final ActivityRoleRepository activityRoleRepository;
    private final PrimarySupervisorReplacement primarySupervisorReplacement;
    private final NotificationRepository notificationRepository;
    private final SecurityAuditLogRepository securityAuditLogRepository;

    public PendingAssignmentClaim(PendingAssignmentRepository pendingAssignmentRepository,
            ActivityRoleRepository activityRoleRepository, PrimarySupervisorReplacement primarySupervisorReplacement,
            NotificationRepository notificationRepository, SecurityAuditLogRepository securityAuditLogRepository) {
        this.pendingAssignmentRepository = pendingAssignmentRepository;
        this.activityRoleRepository = activityRoleRepository;
        this.primarySupervisorReplacement = primarySupervisorReplacement;
        this.notificationRepository = notificationRepository;
        this.securityAuditLogRepository = securityAuditLogRepository;
    }

    // UC-011 BR-003: Each Pending Assignment of the email address becomes an active role at sign-in.
    public void claim(long userAccountId, String email, OffsetDateTime now) {
        for (PendingAssignment assignment : pendingAssignmentRepository.findByEmail(email)) {
            long activityId = assignment.activityId();
            Optional<ActivityRoleType> current = activityRoleRepository.findRole(activityId, userAccountId);
            if (assignment.role() == ActivityRoleType.PRIMARY_SUPERVISOR) {
                activityRoleRepository.findPrimarySupervisor(activityId)
                        .filter(former -> former != userAccountId)
                        .ifPresent(former -> primarySupervisorReplacement.replace(activityId, former,
                                assignment.formerPrimaryKeepsMember(), assignment.createdById(), now));
                if (current.isPresent()) {
                    activityRoleRepository.changeRole(activityId, userAccountId, ActivityRoleType.PRIMARY_SUPERVISOR);
                }
                else {
                    activityRoleRepository.insert(activityId, userAccountId, ActivityRoleType.PRIMARY_SUPERVISOR, now);
                }
                auditRoleChange(userAccountId, assignment, ActivityRoleType.PRIMARY_SUPERVISOR.value(), now);
                // UC-040 BR-008: The open group that the Activity has no Primary Supervisor is completed elsewhere.
                notificationRepository.closeOpen(activityId, NotificationType.NO_PRIMARY_SUPERVISOR,
                        NotificationType.COMPLETED_ELSEWHERE, now);
            }
            else if (current.isEmpty()) {
                activityRoleRepository.insert(activityId, userAccountId, assignment.role(), now);
                auditRoleChange(userAccountId, assignment, assignment.role().value(), now);
            }
            pendingAssignmentRepository.delete(assignment.id());
        }
    }

    private void auditRoleChange(long userAccountId, PendingAssignment assignment, String role, OffsetDateTime now) {
        securityAuditLogRepository.insert(new SecurityAuditLogEntry(SecurityAuditEventType.ROLE_CHANGE,
                userAccountId, assignment.createdById(), assignment.activityId(), null, null, role, now));
    }
}
