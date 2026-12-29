package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.activity.ActivityRoleRepository;
import dev.casteels.baropkamp.activity.PendingAssignmentClaim;
import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.validation.annotation.Validated;

/**
 * UC-011 Sign In with a password, and with the code of a Second Factor when the password has one. Claiming the
 * Pending Assignments and recognising the device are left to {@link PendingAssignmentClaim} and
 * {@link KnownDevices}.
 */
@Service
@Validated
@Transactional(readOnly = true)
public class SignInService {

    private static final Duration FAILURE_WINDOW = Duration.ofMinutes(15);
    private static final Duration BLOCK = Duration.ofMinutes(15);
    private static final int FAILURES_BEFORE_BLOCK = 4;

    private final UserAccountRepository userAccountRepository;
    private final SignInMethodRepository signInMethodRepository;
    private final PasswordSignInGuardRepository guardRepository;
    private final ActivityRoleRepository activityRoleRepository;
    private final PendingAssignmentClaim pendingAssignmentClaim;
    private final KnownDevices knownDevices;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final BlockReporter blockReporter;
    private final SecondFactorSecrets secondFactorSecrets;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;
    private final String standInPasswordHash;

    public SignInService(UserAccountRepository userAccountRepository, SignInMethodRepository signInMethodRepository,
            PasswordSignInGuardRepository guardRepository, ActivityRoleRepository activityRoleRepository,
            PendingAssignmentClaim pendingAssignmentClaim, KnownDevices knownDevices,
            SecurityAuditLogRepository securityAuditLogRepository, BlockReporter blockReporter,
            SecondFactorSecrets secondFactorSecrets, PasswordEncoder passwordEncoder,
            TransactionTemplate transactionTemplate, Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.signInMethodRepository = signInMethodRepository;
        this.guardRepository = guardRepository;
        this.activityRoleRepository = activityRoleRepository;
        this.pendingAssignmentClaim = pendingAssignmentClaim;
        this.knownDevices = knownDevices;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.blockReporter = blockReporter;
        this.secondFactorSecrets = secondFactorSecrets;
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

    private record CodeRequired(PasswordSignInMethod method) implements Attempt {
    }

    /**
     * UC-011 A2 steps 1–2 to step 7: checks the password; asks for the code when the password has a Second
     * Factor (A2 step 3), and otherwise signs the Staff User in with the reminder of A12. A3 when the password
     * is wrong, A7 when password sign-in for the address is blocked.
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public SignInOutcome signInWithPassword(@Valid PasswordSignIn command) {
        // UC-011 BR-002: Failures count per email address entered, ignoring upper and lower case.
        String address = command.email().strip().toLowerCase(Locale.ROOT);
        OffsetDateTime now = OffsetDateTime.now(clock);
        Attempt attempt = transactionTemplate.execute(status -> attempt(address, command, now));
        return outcome(attempt, command.deviceIdentifier(), command.userAgent(), now);
    }

    /**
     * UC-011 A2 step 3 to step 7: checks the code of the Second Factor after the right password; A3 when it is
     * wrong, A7 when password sign-in for the address is blocked by now.
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public SignInOutcome signInWithSecondFactor(PendingSecondFactor pending, String code, String deviceIdentifier,
            String userAgent) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        Attempt attempt = transactionTemplate.execute(status -> codeAttempt(pending, code, now));
        return outcome(attempt, deviceIdentifier, userAgent, now);
    }

    private SignInOutcome outcome(Attempt attempt, String deviceIdentifier, String userAgent, OffsetDateTime now) {
        return switch (attempt) {
            case Refused refused -> {
                if (refused.blockedAccountName() != null) {
                    // UC-011 BR-002: A block is reported only when the address belongs to a User Account.
                    blockReporter.report(refused.blockedAccountName(), now.truncatedTo(ChronoUnit.SECONDS));
                }
                yield refused.outcome();
            }
            case CodeRequired required -> new SignInOutcome.SecondFactorRequired(new PendingSecondFactor(
                    required.method().userAccountId(), required.method().email().toLowerCase(Locale.ROOT)));
            case Verified verified -> signIn(verified.method(), deviceIdentifier, userAgent, now);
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
        if (passwordMatches(method, command.password())) {
            // UC-011 BR-001: The code of the Second Factor is asked for after the right password.
            return method.get().hasSecondFactor() ? new CodeRequired(method.get()) : new Verified(method.get());
        }
        return fail(owner, address, now);
    }

    private Attempt codeAttempt(PendingSecondFactor pending, String code, OffsetDateTime now) {
        String address = pending.address();
        guardRepository.lock(address);
        guardRepository.removePassed(address, now.minus(FAILURE_WINDOW), now);
        Optional<UserAccountSummary> owner = userAccountRepository.findByEmail(address);
        // UC-011 A2 step 3: the address must still not be blocked; during a block no code is checked.
        if (guardRepository.isBlocked(address, now)) {
            auditFailedSignIn(owner, address, now);
            return new Refused(new SignInOutcome.Blocked(), null);
        }
        Optional<PasswordSignInMethod> method = signInMethodRepository.findEnabledPassword(address)
                .filter(found -> found.status() == UserAccountStatus.ACTIVE)
                .filter(found -> found.userAccountId() == pending.userAccountId())
                .filter(PasswordSignInMethod::hasSecondFactor);
        // UC-011 BR-001: Only the code of the moment of its secret signs in (UC-046 BR-001).
        if (method.isPresent() && SecondFactor.matches(
                secondFactorSecrets.decrypt(method.get().encryptedSecondFactor()), code, now.toInstant())) {
            return new Verified(method.get());
        }
        return fail(owner, address, now);
    }

    // UC-011 BR-002: A wrong password and a wrong code count alike toward the block of the address.
    private Attempt fail(Optional<UserAccountSummary> owner, String address, OffsetDateTime now) {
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

    // UC-011 BR-005: Every attempt checks a password, so its time does not show whether an account exists.
    private boolean passwordMatches(Optional<PasswordSignInMethod> method, String entered) {
        String password = entered == null ? "" : entered;
        boolean matches = passwordEncoder.matches(password,
                method.map(PasswordSignInMethod::passwordHash).orElse(standInPasswordHash));
        return method.isPresent() && matches;
    }

    private void auditFailedSignIn(Optional<UserAccountSummary> owner, String address, OffsetDateTime now) {
        securityAuditLogRepository.insert(new SecurityAuditLogEntry(SecurityAuditEventType.FAILED_SIGN_IN,
                owner.map(UserAccountSummary::id).orElse(null), null, null, address, null, null, now));
    }

    private SignInOutcome signIn(PasswordSignInMethod method, String browserIdentifier, String userAgent,
            OffsetDateTime now) {
        OffsetDateTime signedInAt = now.truncatedTo(ChronoUnit.SECONDS);
        String deviceIdentifier = knownDevices.identifier(browserIdentifier);
        SignInOutcome.SignedIn signedIn = transactionTemplate.execute(status -> {
            long id = method.userAccountId();
            pendingAssignmentClaim.claim(id, method.email(), now);
            securityAuditLogRepository.insert(new SecurityAuditLogEntry(SecurityAuditEventType.SIGN_IN, id, id,
                    null, null, null, null, now));
            userAccountRepository.setLastSignIn(id, signedInAt);
            // UC-011 BR-002: Every successful sign-in sets the count of its email address back to zero.
            guardRepository.removeFailures(method.email().toLowerCase(Locale.ROOT));
            SignedInStaffUser staffUser = new SignedInStaffUser(id, method.name(), method.email(),
                    userAccountRepository.isPlatformHost(id));
            // UC-011 BR-009: A password sign-in without Second Factor is followed by the reminder (A12).
            return selectActivity(staffUser, deviceIdentifier, !method.hasSecondFactor());
        });
        knownDevices.recognise(method, deviceIdentifier, userAgent, now);
        return signedIn;
    }

    // UC-011 BR-004: The Activity selected last, else the only one; with several, the Staff User chooses (A9).
    private SignInOutcome.SignedIn selectActivity(SignedInStaffUser staffUser, String deviceIdentifier,
            boolean secondFactorReminder) {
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
        return new SignInOutcome.SignedIn(staffUser, selected, toChoose, deviceIdentifier, secondFactorReminder);
    }
}
