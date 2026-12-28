package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.activity.ActivityRoleRepository;
import dev.casteels.baropkamp.activity.ActivityRoleType;
import dev.casteels.baropkamp.activity.PendingAssignment;
import dev.casteels.baropkamp.activity.PendingAssignmentRepository;
import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import dev.casteels.baropkamp.notification.NotificationRepository;
import dev.casteels.baropkamp.notification.NotificationType;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.validation.annotation.Validated;

/**
 * UC-011 Sign In with a password and a second factor.
 */
@Service
@Validated
@Transactional(readOnly = true)
public class SignInService {

    private static final Logger LOG = LoggerFactory.getLogger(SignInService.class);

    private static final Duration FAILURE_WINDOW = Duration.ofMinutes(15);
    private static final Duration BLOCK = Duration.ofMinutes(15);
    private static final int FAILURES_BEFORE_BLOCK = 4;
    private static final Duration DEVICE_VALIDITY = Duration.ofDays(365);
    private static final String DEVICE_IDENTIFIER = "[A-Za-z0-9_-]{43}";
    // a second factor secret for addresses without one, so that they take the same time (BR-005)
    private static final String STAND_IN_SECRET = "JBSWY3DPEHPK3PXPJBSWY3DPEHPK3PXP";

    private final UserAccountRepository userAccountRepository;
    private final SignInMethodRepository signInMethodRepository;
    private final PasswordSignInGuardRepository guardRepository;
    private final KnownDeviceRepository knownDeviceRepository;
    private final ActivityRoleRepository activityRoleRepository;
    private final PendingAssignmentRepository pendingAssignmentRepository;
    private final NotificationRepository notificationRepository;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final SignInMailer signInMailer;
    private final BlockReporter blockReporter;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();
    private final String standInPasswordHash;

    public SignInService(UserAccountRepository userAccountRepository, SignInMethodRepository signInMethodRepository,
            PasswordSignInGuardRepository guardRepository, KnownDeviceRepository knownDeviceRepository,
            ActivityRoleRepository activityRoleRepository, PendingAssignmentRepository pendingAssignmentRepository,
            NotificationRepository notificationRepository, SecurityAuditLogRepository securityAuditLogRepository,
            SignInMailer signInMailer, BlockReporter blockReporter, PasswordEncoder passwordEncoder,
            TransactionTemplate transactionTemplate, Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.signInMethodRepository = signInMethodRepository;
        this.guardRepository = guardRepository;
        this.knownDeviceRepository = knownDeviceRepository;
        this.activityRoleRepository = activityRoleRepository;
        this.pendingAssignmentRepository = pendingAssignmentRepository;
        this.notificationRepository = notificationRepository;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.signInMailer = signInMailer;
        this.blockReporter = blockReporter;
        this.passwordEncoder = passwordEncoder;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
        this.standInPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    private sealed interface Attempt {
    }

    private record Refused(SignInOutcome outcome, String blockedAccountName) implements Attempt {
    }

    private record Verified(PasswordSignInMethod method) implements Attempt {
    }

    /**
     * UC-011 A2 to step 7: signs a Staff User in with a password and a second factor; A3 when they are wrong,
     * A7 when password sign-in for the address is blocked.
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public SignInOutcome signInWithPassword(@Valid PasswordSignIn command) {
        // UC-011 BR-002: Failures count per email address entered, ignoring upper and lower case.
        String address = command.email().strip().toLowerCase(Locale.ROOT);
        OffsetDateTime now = OffsetDateTime.now(clock);
        Attempt attempt = transactionTemplate.execute(status -> attempt(address, command, now));
        return switch (attempt) {
            case Refused refused -> {
                if (refused.blockedAccountName() != null) {
                    // UC-011 BR-002: A block is reported only when the address belongs to a User Account.
                    blockReporter.report(refused.blockedAccountName(), now.truncatedTo(ChronoUnit.SECONDS));
                }
                yield refused.outcome();
            }
            case Verified verified -> signIn(verified.method(), command.deviceIdentifier(), command.userAgent(), now);
        };
    }

    private Attempt attempt(String address, PasswordSignIn command, OffsetDateTime now) {
        guardRepository.lock(address);
        guardRepository.removePassed(address, now.minus(FAILURE_WINDOW), now);
        Optional<UserAccountSummary> owner = userAccountRepository.findByEmail(address);
        // UC-011 A7: During a block no password is checked, and the attempt does not count.
        if (guardRepository.isBlocked(address, now)) {
            auditFailedSignIn(owner, address, now);
            return new Refused(new SignInOutcome.Blocked(), null);
        }
        Optional<PasswordSignInMethod> method = signInMethodRepository.findEnabledPassword(address)
                .filter(found -> found.status() == UserAccountStatus.ACTIVE);
        if (verify(method, command, now)) {
            return new Verified(method.orElseThrow());
        }
        auditFailedSignIn(owner, address, now);
        // UC-011 BR-002: The fifth failure while four earlier ones are under 15 minutes old blocks for 15 minutes.
        if (guardRepository.countFailures(address) >= FAILURES_BEFORE_BLOCK) {
            guardRepository.removeFailures(address);
            guardRepository.insertBlock(address, now.plus(BLOCK));
            return new Refused(new SignInOutcome.Blocked(), owner.map(UserAccountSummary::name).orElse(null));
        }
        guardRepository.insertFailure(address, now);
        return new Refused(new SignInOutcome.Failed(), null);
    }

    // UC-011 BR-001: Password sign-in always requires the second factor.
    // UC-011 BR-005: Every attempt checks a password and a code, so its time does not show whether an account exists.
    private boolean verify(Optional<PasswordSignInMethod> method, PasswordSignIn command, OffsetDateTime now) {
        String password = command.password() == null ? "" : command.password();
        boolean passwordMatches = passwordEncoder.matches(password,
                method.map(PasswordSignInMethod::passwordHash).orElse(standInPasswordHash));
        boolean secondFactorMatches = SecondFactor.matches(
                method.map(PasswordSignInMethod::secondFactorSecret).orElse(STAND_IN_SECRET),
                command.secondFactor(), now.toInstant());
        return method.isPresent() && passwordMatches && secondFactorMatches;
    }

    private void auditFailedSignIn(Optional<UserAccountSummary> owner, String address, OffsetDateTime now) {
        securityAuditLogRepository.insert(new SecurityAuditLogEntry(SecurityAuditEventType.FAILED_SIGN_IN,
                owner.map(UserAccountSummary::id).orElse(null), null, null, address, null, null, now));
    }

    private SignInOutcome signIn(PasswordSignInMethod method, String browserIdentifier, String userAgent,
            OffsetDateTime now) {
        OffsetDateTime signedInAt = now.truncatedTo(ChronoUnit.SECONDS);
        String deviceIdentifier = browserIdentifier != null && browserIdentifier.matches(DEVICE_IDENTIFIER)
                ? browserIdentifier : newDeviceIdentifier();
        String fingerprint = fingerprint(deviceIdentifier);
        String device = DeviceDescription.of(userAgent);
        SignInOutcome.SignedIn signedIn = transactionTemplate.execute(status -> {
            long id = method.userAccountId();
            activatePendingAssignments(id, method.email(), now);
            securityAuditLogRepository.insert(new SecurityAuditLogEntry(SecurityAuditEventType.SIGN_IN, id, id,
                    null, null, null, null, now));
            userAccountRepository.setLastSignIn(id, signedInAt);
            // UC-011 BR-002: Every successful sign-in sets the count of its email address back to zero.
            guardRepository.removeFailures(method.email().toLowerCase(Locale.ROOT));
            SignedInStaffUser staffUser = new SignedInStaffUser(id, method.name(), method.email(),
                    userAccountRepository.isPlatformHost(id));
            return selectActivity(staffUser, deviceIdentifier);
        });
        boolean known = Boolean.TRUE.equals(transactionTemplate.execute(status -> {
            if (!knownDeviceRepository.isKnown(method.userAccountId(), fingerprint, now.minus(DEVICE_VALIDITY))) {
                return false;
            }
            // UC-011 BR-006: A sign-in from a known device keeps it known for another year.
            knownDeviceRepository.recordSeen(method.userAccountId(), fingerprint, device, signedInAt);
            return true;
        }));
        if (!known) {
            notifyNewDevice(method, fingerprint, device, signedInAt);
        }
        return signedIn;
    }

    // UC-011 A5: A new device gets the sign-in notification, and is known once the Email Service accepted it.
    private void notifyNewDevice(PasswordSignInMethod method, String fingerprint, String device,
            OffsetDateTime signedInAt) {
        try {
            signInMailer.sendSignInNotification(method.name(), method.email(), signedInAt, device);
        }
        catch (MailException ex) {
            // UC-011 A10: the device stays unknown, so the next sign-in from it sends the notification again
            LOG.warn("Sign-in notification for User Account {} was not sent", method.userAccountId(), ex);
            return;
        }
        transactionTemplate.executeWithoutResult(status ->
                knownDeviceRepository.recordSeen(method.userAccountId(), fingerprint, device, signedInAt));
    }

    // UC-011 BR-003: Each Pending Assignment of the email address becomes an active role at sign-in.
    private void activatePendingAssignments(long userAccountId, String email, OffsetDateTime now) {
        for (PendingAssignment assignment : pendingAssignmentRepository.findByEmail(email)) {
            long activityId = assignment.activityId();
            Optional<ActivityRoleType> current = activityRoleRepository.findRole(activityId, userAccountId);
            if (assignment.role() == ActivityRoleType.PRIMARY_SUPERVISOR) {
                activityRoleRepository.findPrimarySupervisor(activityId)
                        .filter(former -> former != userAccountId)
                        .ifPresent(former -> replacePrimarySupervisor(assignment, former, now));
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

    // UC-004 BR-003: The former Primary Supervisor stays a Member or loses all access, as chosen.
    private void replacePrimarySupervisor(PendingAssignment assignment, long former, OffsetDateTime now) {
        long activityId = assignment.activityId();
        if (assignment.formerPrimaryKeepsMember()) {
            activityRoleRepository.changeRole(activityId, former, ActivityRoleType.MEMBER);
            auditRoleChange(former, assignment, ActivityRoleType.MEMBER.value(), now);
        }
        else {
            activityRoleRepository.delete(activityId, former);
            securityAuditLogRepository.insert(new SecurityAuditLogEntry(SecurityAuditEventType.ACCESS_REMOVED,
                    former, assignment.createdById(), activityId, null, null, null, now));
            notificationRepository.hideActivityNotifications(former, activityId, now);
        }
    }

    private void auditRoleChange(long userAccountId, PendingAssignment assignment, String role, OffsetDateTime now) {
        securityAuditLogRepository.insert(new SecurityAuditLogEntry(SecurityAuditEventType.ROLE_CHANGE,
                userAccountId, assignment.createdById(), assignment.activityId(), null, null, role, now));
    }

    // UC-011 BR-004: The Activity selected last, else the only one; with several, the Staff User chooses (A9).
    private SignInOutcome.SignedIn selectActivity(SignedInStaffUser staffUser, String deviceIdentifier) {
        long id = staffUser.userAccountId();
        List<ActivityOfStaffUser> activities = activityRoleRepository.findActivities(id);
        Optional<Long> last = userAccountRepository.findLastSelectedActivity(id);
        Optional<ActivityOfStaffUser> selected = activities.stream()
                .filter(activity -> last.filter(lastId -> lastId == activity.id()).isPresent())
                .findFirst();
        if (selected.isEmpty() && activities.size() == 1) {
            selected = Optional.of(activities.getFirst());
            userAccountRepository.setLastSelectedActivity(id, selected.get().id());
        }
        List<ActivityOfStaffUser> toChoose = selected.isEmpty() && activities.size() > 1 ? activities : List.of();
        return new SignInOutcome.SignedIn(staffUser, selected, toChoose, deviceIdentifier);
    }

    /**
     * UC-011 A9 steps 2–3: makes the chosen Activity the Selected Activity and remembers it as selected last.
     * @throws IllegalArgumentException when the Staff User has no role in it, or it is Anonymised
     */
    @Transactional
    public ActivityOfStaffUser chooseActivity(long userAccountId, long activityId) {
        ActivityOfStaffUser chosen = activityRoleRepository.findActivities(userAccountId).stream()
                .filter(activity -> activity.id() == activityId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No role in Activity " + activityId));
        // UC-011 BR-004: The chosen Activity is remembered as the Activity selected last.
        userAccountRepository.setLastSelectedActivity(userAccountId, activityId);
        return chosen;
    }

    private String newDeviceIdentifier() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // UC-011 BR-006: Only a hash of the identifier in the browser is kept.
    private static String fingerprint(String deviceIdentifier) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(deviceIdentifier.getBytes(StandardCharsets.US_ASCII)));
        }
        catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }
}
