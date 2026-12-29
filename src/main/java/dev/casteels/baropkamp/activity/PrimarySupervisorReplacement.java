package dev.casteels.baropkamp.activity;

import com.vaadin.flow.i18n.I18NProvider;
import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import dev.casteels.baropkamp.notification.NotificationRepository;
import dev.casteels.baropkamp.notification.NotificationType;
import java.time.OffsetDateTime;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Gives a replaced Primary Supervisor the remaining access the Platform Host chose, both when a replacement is
 * appointed at once (UC-004 step 5) and when a Pending Assignment is claimed at sign-in (UC-011 step 6). Runs in
 * the transaction of its caller.
 */
@Component
public class PrimarySupervisorReplacement {

    private static final Locale DUTCH = Locale.of("nl");

    private final ActivityRoleRepository activityRoleRepository;
    private final ActivityRepository activityRepository;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final NotificationRepository notificationRepository;
    private final I18NProvider translations;

    public PrimarySupervisorReplacement(ActivityRoleRepository activityRoleRepository,
            ActivityRepository activityRepository, SecurityAuditLogRepository securityAuditLogRepository,
            NotificationRepository notificationRepository, I18NProvider translations) {
        this.activityRoleRepository = activityRoleRepository;
        this.activityRepository = activityRepository;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.notificationRepository = notificationRepository;
        this.translations = translations;
    }

    // UC-004 BR-003: The former Primary Supervisor stays a Member or loses all access, as chosen.
    public void replace(long activityId, long former, boolean keepsMember, long actorId, OffsetDateTime now) {
        if (keepsMember) {
            activityRoleRepository.changeRole(activityId, former, ActivityRoleType.MEMBER);
            securityAuditLogRepository.insert(new SecurityAuditLogEntry(SecurityAuditEventType.ROLE_CHANGE,
                    former, actorId, activityId, null, null, ActivityRoleType.MEMBER.value(), now));
            return;
        }
        activityRoleRepository.delete(activityId, former);
        securityAuditLogRepository.insert(new SecurityAuditLogEntry(SecurityAuditEventType.ACCESS_REMOVED,
                former, actorId, activityId, null, null, null, now));
        notificationRepository.hideActivityNotifications(former, activityId, now);
        // UC-004 BR-003: an acknowledgement-only notice without operational data, outside the hidden ones
        String activityName = activityRepository.findName(activityId).orElseThrow();
        notificationRepository.insertAcknowledgement(former, NotificationType.ACCESS_REMOVED,
                translations.getTranslation("appoint-primary.access-removed", DUTCH, activityName),
                notificationRepository.nextGroup(), now);
    }
}
