package dev.casteels.baropkamp.account;

import com.vaadin.flow.i18n.I18NProvider;
import dev.casteels.baropkamp.account.PrimarySupervisorAppointment.Outcome;
import dev.casteels.baropkamp.activity.ActivityOption;
import dev.casteels.baropkamp.activity.ActivityRepository;
import dev.casteels.baropkamp.activity.ActivityRoleRepository;
import dev.casteels.baropkamp.activity.ActivityRoleType;
import dev.casteels.baropkamp.activity.PendingAssignment;
import dev.casteels.baropkamp.activity.PendingAssignmentRepository;
import dev.casteels.baropkamp.activity.PrimarySupervisorReplacement;
import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import dev.casteels.baropkamp.notification.NotificationRepository;
import dev.casteels.baropkamp.notification.NotificationType;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.validation.annotation.Validated;

/**
 * UC-004 Appoint Primary Supervisor: the Platform Host gives an Activity its one named final responsible person.
 * The emails go out after the changes are stored, so a refused email keeps the appointment (OQ-183).
 */
@Service
@Validated
@Transactional(readOnly = true)
public class PrimarySupervisorService {

    private static final Logger LOG = LoggerFactory.getLogger(PrimarySupervisorService.class);
    private static final Duration INVITATION_VALIDITY = Duration.ofDays(14);
    private static final Locale DUTCH = Locale.of("nl");

    private final ActivityRepository activityRepository;
    private final ActivityRoleRepository activityRoleRepository;
    private final PendingAssignmentRepository pendingAssignmentRepository;
    private final PrimarySupervisorReplacement replacement;
    private final UserAccountRepository userAccountRepository;
    private final InvitationRepository invitationRepository;
    private final InvitationMailer mailer;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final NotificationRepository notificationRepository;
    private final I18NProvider translations;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public PrimarySupervisorService(ActivityRepository activityRepository,
            ActivityRoleRepository activityRoleRepository, PendingAssignmentRepository pendingAssignmentRepository,
            PrimarySupervisorReplacement replacement, UserAccountRepository userAccountRepository,
            InvitationRepository invitationRepository, InvitationMailer mailer,
            SecurityAuditLogRepository securityAuditLogRepository, NotificationRepository notificationRepository,
            I18NProvider translations, TransactionTemplate transactionTemplate, Clock clock) {
        this.activityRepository = activityRepository;
        this.activityRoleRepository = activityRoleRepository;
        this.pendingAssignmentRepository = pendingAssignmentRepository;
        this.replacement = replacement;
        this.userAccountRepository = userAccountRepository;
        this.invitationRepository = invitationRepository;
        this.mailer = mailer;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.notificationRepository = notificationRepository;
        this.translations = translations;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /** UC-004 step 1: the Activities whose Primary Supervisor the Platform Host can appoint. */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    public List<ActivityOption> activities() {
        return activityRepository.findAppointable();
    }

    /** UC-004 A4: the current Primary Supervisor of the Activity, if any. */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    public Optional<UserAccountSummary> currentPrimarySupervisor(long activityId) {
        return activityRoleRepository.findPrimarySupervisor(activityId).flatMap(userAccountRepository::findById);
    }

    /** UC-004 step 2, BR-007: searches all User Accounts of the platform by name or email address. */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    public List<UserAccountSummary> search(String term, int offset, int limit) {
        return userAccountRepository.search(term.strip(), offset, limit);
    }

    @PreAuthorize("hasRole('PLATFORM_HOST')")
    public int count(String term) {
        return userAccountRepository.count(term.strip());
    }

    /**
     * UC-004 steps 3–6 and A1–A8: appoints the person as Primary Supervisor, at once or as a Pending Assignment.
     * @throws ReplacementChoiceRequiredException when the Activity has a Primary Supervisor and A4 chose nothing
     */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public PrimarySupervisorAppointment appoint(@Valid AppointPrimarySupervisor command, long platformHostId) {
        String name = command.name().strip();
        String email = command.email().strip();
        InvitationToken token = InvitationToken.generate();
        Stored stored = transactionTemplate.execute(status -> store(command.activityId(), name, email,
                command.formerKeepsMember(), platformHostId, OffsetDateTime.now(clock)));
        boolean emailSent = switch (stored.outcome()) {
            case APPOINTED -> sendAppointed(stored);
            case INVITED -> sendInvitation(stored, token);
            case DISABLED, ALREADY_PRIMARY -> false;
        };
        return new PrimarySupervisorAppointment(stored.outcome(), stored.account().name(), stored.activityName(),
                emailSent);
    }

    private record Stored(Outcome outcome, UserAccountSummary account, long activityId, String activityName,
            long notificationId) {
    }

    private Stored store(long activityId, String name, String email, Boolean formerKeepsMember, long platformHostId,
            OffsetDateTime now) {
        ActivityOption activity = activityRepository.findAppointable(activityId)
                .orElseThrow(() -> new IllegalArgumentException("No Activity to appoint for: " + activityId));
        Optional<Long> current = activityRoleRepository.findPrimarySupervisor(activityId);
        Optional<UserAccountSummary> found = userAccountRepository.findByEmail(email);
        if (found.isPresent() && current.filter(id -> id == found.get().id()).isPresent()) {
            // OQ-184: appointing the current Primary Supervisor again changes nothing
            return new Stored(Outcome.ALREADY_PRIMARY, found.get(), activityId, activity.name(), 0);
        }
        // UC-004 BR-003: The remaining access of a replaced Primary Supervisor is chosen, never by default.
        if (current.isPresent() && formerKeepsMember == null) {
            throw new ReplacementChoiceRequiredException();
        }
        Boolean keepsMember = current.isPresent() ? formerKeepsMember : null;
        // UC-004 BR-006: the latest appointment counts; another pending Primary Supervisor is withdrawn
        pendingAssignmentRepository.deleteOtherPrimarySupervisors(activityId, email);
        // UC-004 BR-002: without an active User Account only a Pending Assignment is recorded, no role
        if (found.isEmpty()) {
            // UC-004 A1: a new invited User Account with a Pending Assignment as Primary Supervisor
            long id = userAccountRepository.insertInvited(name, email, now);
            audit(SecurityAuditEventType.ACCOUNT_CREATED, id, platformHostId, null, now);
            UserAccountSummary account = new UserAccountSummary(id, name, email, UserAccountStatus.INVITED);
            recordPending(activityId, email, keepsMember, platformHostId, now);
            audit(SecurityAuditEventType.PENDING_ASSIGNMENT, id, platformHostId, activityId, now);
            return new Stored(Outcome.INVITED, account, activityId, activity.name(), 0);
        }
        UserAccountSummary account = found.get();
        Optional<PendingAssignment> pending = pendingAssignmentRepository.find(activityId, account.email());
        if (account.status() == UserAccountStatus.ACTIVE) {
            return new Stored(Outcome.APPOINTED, account, activityId, activity.name(),
                    appointNow(activityId, account, pending, current, keepsMember, platformHostId, now));
        }
        // UC-004 BR-004: an invited or disabled User Account gets a Pending Assignment as Primary Supervisor
        recordPending(activityId, account.email(), keepsMember, platformHostId, now);
        audit(SecurityAuditEventType.PENDING_ASSIGNMENT, account.id(), platformHostId, activityId, now);
        if (account.status() == UserAccountStatus.DISABLED) {
            notifyPlatformHosts(account, activity.name(), now);
            return new Stored(Outcome.DISABLED, account, activityId, activity.name(), 0);
        }
        return new Stored(Outcome.INVITED, account, activityId, activity.name(), 0);
    }

    // UC-004 BR-006: One Pending Assignment per email address and Activity; an existing one is promoted (A7).
    private void recordPending(long activityId, String email, Boolean keepsMember, long platformHostId,
            OffsetDateTime now) {
        pendingAssignmentRepository.find(activityId, email).ifPresentOrElse(
                pending -> pendingAssignmentRepository.promoteToPrimarySupervisor(pending.id(), keepsMember),
                () -> pendingAssignmentRepository.insertPrimarySupervisor(activityId, email, keepsMember,
                        platformHostId, now));
    }

    // UC-004 BR-001: An Activity has at most one Primary Supervisor; the former one is replaced first.
    private long appointNow(long activityId, UserAccountSummary account, Optional<PendingAssignment> pending,
            Optional<Long> current, Boolean keepsMember, long platformHostId, OffsetDateTime now) {
        current.ifPresent(former -> replacement.replace(activityId, former, keepsMember, platformHostId, now));
        // UC-004 BR-006, A8: an unclaimed Pending Assignment of an active User Account is replaced at once
        pending.ifPresent(assignment -> pendingAssignmentRepository.delete(assignment.id()));
        // UC-004 BR-005, A6: an existing Member or Assistant Supervisor role becomes the Primary Supervisor role
        if (activityRoleRepository.findRole(activityId, account.id()).isPresent()) {
            activityRoleRepository.changeRole(activityId, account.id(), ActivityRoleType.PRIMARY_SUPERVISOR);
        }
        else {
            activityRoleRepository.insert(activityId, account.id(), ActivityRoleType.PRIMARY_SUPERVISOR, now);
        }
        securityAuditLogRepository.insert(new SecurityAuditLogEntry(SecurityAuditEventType.ROLE_CHANGE,
                account.id(), platformHostId, activityId, null, null, ActivityRoleType.PRIMARY_SUPERVISOR.value(),
                now));
        // UC-040 BR-008: The open group that the Activity has no Primary Supervisor is completed elsewhere.
        notificationRepository.closeOpen(activityId, NotificationType.NO_PRIMARY_SUPERVISOR,
                NotificationType.COMPLETED_ELSEWHERE, now);
        String activityName = activityRepository.findName(activityId).orElseThrow();
        return notificationRepository.insertActivityAcknowledgement(account.id(), activityId,
                NotificationType.PRIMARY_SUPERVISOR_APPOINTED,
                translations.getTranslation("appoint-primary.notification", DUTCH, activityName),
                notificationRepository.nextGroup(), now);
    }

    // UC-004 A3, FR-113: every Platform Host gets a Platform-Level Notification, the person no email.
    private void notifyPlatformHosts(UserAccountSummary account, String activityName, OffsetDateTime now) {
        long group = notificationRepository.nextGroup();
        String message = translations.getTranslation("appoint-primary.disabled-notification", DUTCH,
                account.name(), activityName);
        for (UserAccountSummary host : userAccountRepository.findActivePlatformHosts()) {
            notificationRepository.insertPlatformLevelAcknowledgement(host.id(),
                    NotificationType.ASSIGNMENT_TO_DISABLED_ACCOUNT, message, group, now);
        }
    }

    private boolean sendAppointed(Stored stored) {
        try {
            mailer.sendAppointed(stored.account().name(), stored.account().email(), stored.activityName());
        }
        catch (MailException ex) {
            // OQ-183: the appointment stays; the Platform Host sees that the email was not sent
            LOG.warn("Appointment email for User Account {} was not sent", stored.account().id(), ex);
            return false;
        }
        transactionTemplate.executeWithoutResult(status ->
                notificationRepository.markEmailSent(stored.notificationId(), OffsetDateTime.now(clock)));
        return true;
    }

    private boolean sendInvitation(Stored stored, InvitationToken token) {
        // UC-009 BR-004: One hand-over moment, in whole seconds, sets the expiry in email and record.
        OffsetDateTime handoverAt = OffsetDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        OffsetDateTime expiresAt = handoverAt.plus(INVITATION_VALIDITY);
        UserAccountSummary account = stored.account();
        try {
            mailer.sendPrimarySupervisorInvitation(account.name(), account.email(), token.token(), expiresAt,
                    stored.activityName());
        }
        catch (MailException ex) {
            // OQ-183: the Pending Assignment stays, the earlier Invitation links too; the Platform Host can resend
            LOG.warn("Invitation email for User Account {} was not sent", account.id(), ex);
            return false;
        }
        transactionTemplate.executeWithoutResult(status -> {
            // UC-004 A2, A7: the new single-use Invitation makes every earlier link invalid at once (UC-043 BR-002)
            invitationRepository.invalidateValid(account.id(), handoverAt);
            invitationRepository.insert(account.id(), token.hash(), handoverAt, expiresAt);
        });
        return true;
    }

    private void audit(SecurityAuditEventType type, long userAccountId, long platformHostId, Long activityId,
            OffsetDateTime now) {
        securityAuditLogRepository.insert(new SecurityAuditLogEntry(type, userAccountId, platformHostId, activityId,
                null, null, type == SecurityAuditEventType.PENDING_ASSIGNMENT
                        ? ActivityRoleType.PRIMARY_SUPERVISOR.value() : null, now));
    }
}
