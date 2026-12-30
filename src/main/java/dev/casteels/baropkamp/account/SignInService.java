package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.activity.PendingAssignmentClaim;
import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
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
 * UC-011 Sign In with a Passkey, or with a password and the code of a Second Factor when it has one. Claiming the
 * Pending Assignments and recognising the device are left to {@link PendingAssignmentClaim} and
 * {@link KnownDevices}.
 */
@Service
@Validated
@Transactional(readOnly = true)
public class SignInService {

    private final UserAccountRepository userAccountRepository;
    private final SignInMethodRepository signInMethodRepository;
    private final PasswordSignInGuardRepository guardRepository;
    private final PasswordSignInGuard guard;
    private final ActivitySelection activitySelection;
    private final PendingAssignmentClaim pendingAssignmentClaim;
    private final KnownDevices knownDevices;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final SecondFactorSecrets secondFactorSecrets;
    private final Passkeys passkeys;
    private final PasskeyCredentialRepository passkeyCredentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final RecoveryCodes recoveryCodes;
    private final SignInMailer signInMailer;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;
    private final String standInPasswordHash;

    public SignInService(UserAccountRepository userAccountRepository, SignInMethodRepository signInMethodRepository,
            PasswordSignInGuardRepository guardRepository, PasswordSignInGuard guard,
            ActivitySelection activitySelection, PendingAssignmentClaim pendingAssignmentClaim,
            KnownDevices knownDevices, SecurityAuditLogRepository securityAuditLogRepository,
            SecondFactorSecrets secondFactorSecrets, Passkeys passkeys,
            PasskeyCredentialRepository passkeyCredentialRepository, PasswordEncoder passwordEncoder,
            RecoveryCodes recoveryCodes, SignInMailer signInMailer, TransactionTemplate transactionTemplate,
            Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.signInMethodRepository = signInMethodRepository;
        this.guardRepository = guardRepository;
        this.guard = guard;
        this.activitySelection = activitySelection;
        this.pendingAssignmentClaim = pendingAssignmentClaim;
        this.knownDevices = knownDevices;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.secondFactorSecrets = secondFactorSecrets;
        this.passkeys = passkeys;
        this.passkeyCredentialRepository = passkeyCredentialRepository;
        this.passwordEncoder = passwordEncoder;
        this.recoveryCodes = recoveryCodes;
        this.signInMailer = signInMailer;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
        this.standInPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }


    private sealed interface Attempt {
    }

    /** @param failure the failure that may have started a block, or null for an attempt during a block */
    private record Refused(SignInOutcome outcome, PasswordSignInGuard.Failure failure) implements Attempt {
    }

    private record Verified(PasswordSignInMethod method) implements Attempt {
    }

    private record CodeRequired(PasswordSignInMethod method) implements Attempt {
    }

    private record RecoveryCodeUsed(PasswordSignInMethod method) implements Attempt {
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

    /**
     * UC-011 A14 to step 7: checks a Recovery Code in place of the code of the Second Factor; a used or unknown
     * code is a wrong code (A3), and A7 when password sign-in for the address is blocked by now.
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public SignInOutcome signInWithRecoveryCode(PendingSecondFactor pending, String recoveryCode,
            String deviceIdentifier, String userAgent) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        Attempt attempt = transactionTemplate.execute(status -> recoveryCodeAttempt(pending, recoveryCode, now));
        return outcome(attempt, deviceIdentifier, userAgent, now);
    }

    /** UC-011 step 2 and A1 step 1: the options a device confirms a Passkey sign-in with. */
    public PasskeyChallenge startPasskeySignIn() {
        return passkeys.startSignIn();
    }

    /**
     * UC-011 steps 3 to 7: checks the Passkey the device confirmed and signs the Staff User in, through the same
     * step 6 as a password sign-in. A4 when no active User Account is linked to the Passkey, A8 when the Passkey
     * did not confirm the sign-in.
     * @param credentialJson what the device answered, as the browser gives it
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public SignInOutcome signInWithPasskey(PasskeyChallenge challenge, String credentialJson,
            String deviceIdentifier, String userAgent) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        Optional<SignedInStaffUser> confirmed;
        try {
            confirmed = transactionTemplate.execute(status -> passkeyAttempt(challenge, credentialJson, now));
        }
        catch (PasskeyNotConfirmedException ex) {
            // UC-011 A8: nothing is recorded, and the attempt does not count toward a block (BR-002)
            return new SignInOutcome.NotConfirmed();
        }
        if (confirmed.isEmpty()) {
            // UC-011 BR-005: the same message as a wrong password
            return new SignInOutcome.Failed();
        }
        // UC-011 BR-009: A sign-in with a Passkey shows no reminder.
        return signIn(confirmed.get(), false, deviceIdentifier, userAgent, now);
    }

    private Optional<SignedInStaffUser> passkeyAttempt(PasskeyChallenge challenge, String credentialJson,
            OffsetDateTime now) {
        var answer = passkeys.readAnswer(credentialJson);
        Optional<PasskeySignInMethod> method = passkeyCredentialRepository.findPasskey(answer.getRawId());
        if (method.isEmpty()) {
            // UC-011 A4: no User Account is linked to the Passkey
            guard.auditFailedSignIn(Optional.empty(), null, now);
            return Optional.empty();
        }
        // UC-011 steps 3-4: the device confirms the Passkey, and its signature counter is stored
        boolean backedUp = passkeys.confirm(challenge, answer);
        passkeyCredentialRepository.setBackedUp(answer.getRawId(), backedUp);
        PasskeySignInMethod found = method.get();
        // UC-011 A4: The User Account linked to the Passkey must be active.
        if (found.status() != UserAccountStatus.ACTIVE || !found.enabled()) {
            guard.auditFailedSignIn(Optional.of(new UserAccountSummary(found.userAccountId(), found.name(),
                    found.email(), found.status())), found.email().toLowerCase(Locale.ROOT), now);
            return Optional.empty();
        }
        // UC-011 step 6: the moment the Passkey was last used (UC-048 step 2)
        passkeyCredentialRepository.setLastUsed(answer.getRawId().toBase64UrlString(),
                now.truncatedTo(ChronoUnit.SECONDS));
        return Optional.of(new SignedInStaffUser(found.userAccountId(), found.name(), found.email(), false, now));
    }

    private SignInOutcome outcome(Attempt attempt, String deviceIdentifier, String userAgent, OffsetDateTime now) {
        return switch (attempt) {
            case Refused refused -> {
                if (refused.failure() != null) {
                    guard.report(refused.failure(), now);
                }
                yield refused.outcome();
            }
            case CodeRequired required -> new SignInOutcome.SecondFactorRequired(new PendingSecondFactor(
                    required.method().userAccountId(), required.method().email().toLowerCase(Locale.ROOT)));
            case RecoveryCodeUsed used -> {
                PasswordSignInMethod method = used.method();
                SignInOutcome signedIn = signIn(new SignedInStaffUser(method.userAccountId(), method.name(),
                        method.email(), false, now), false, deviceIdentifier, userAgent, now);
                // UC-011 BR-011: Every use sends the Recovery Code notification; the sign-in goes on without it.
                signInMailer.sendRecoveryCodeNotification(method.name(), method.email(),
                        now.truncatedTo(ChronoUnit.SECONDS), signInMailer.deviceDescription(userAgent),
                        recoveryCodes.countUnused(method.userAccountId()));
                yield signedIn;
            }
            case Verified verified -> {
                PasswordSignInMethod method = verified.method();
                // UC-011 BR-009: A password sign-in without Second Factor is followed by the reminder (A12),
                // or for a Platform Host by the setup without "Later" (A13).
                yield signIn(new SignedInStaffUser(method.userAccountId(), method.name(), method.email(), false, now),
                        !method.hasSecondFactor(), deviceIdentifier, userAgent, now);
            }
        };
    }

    private Attempt attempt(String address, PasswordSignIn command, OffsetDateTime now) {
        Optional<UserAccountSummary> owner = userAccountRepository.findByEmail(address);
        // UC-011 A7: During a block no password is checked, and the attempt does not count.
        if (guard.blocked(owner, address, now)) {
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
        Optional<UserAccountSummary> owner = userAccountRepository.findByEmail(address);
        // UC-011 A2 step 3: the address must still not be blocked; during a block no code is checked.
        if (guard.blocked(owner, address, now)) {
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

    private Attempt recoveryCodeAttempt(PendingSecondFactor pending, String recoveryCode, OffsetDateTime now) {
        String address = pending.address();
        Optional<UserAccountSummary> owner = userAccountRepository.findByEmail(address);
        // UC-011 A14 step 2: the address must still not be blocked; during a block no code is checked.
        if (guard.blocked(owner, address, now)) {
            return new Refused(new SignInOutcome.Blocked(), null);
        }
        Optional<PasswordSignInMethod> method = signInMethodRepository.findEnabledPassword(address)
                .filter(found -> found.status() == UserAccountStatus.ACTIVE)
                .filter(found -> found.userAccountId() == pending.userAccountId())
                .filter(PasswordSignInMethod::hasSecondFactor);
        // UC-011 BR-011: Only an unused Recovery Code of the current set counts, and it is used up.
        if (method.isPresent() && recoveryCodes.use(pending.userAccountId(), recoveryCode, now)) {
            securityAuditLogRepository.insert(SecurityAuditLogEntry.of(SecurityAuditEventType.RECOVERY_CODE_USED,
                    pending.userAccountId(), pending.userAccountId(), null, null, now));
            return new RecoveryCodeUsed(method.get());
        }
        // UC-011 BR-011: A used, voided or unknown code is a wrong code of the Second Factor.
        return fail(owner, address, now);
    }

    // UC-011 BR-002: A wrong password and a wrong code count alike toward the block of the address.
    private Attempt fail(Optional<UserAccountSummary> owner, String address, OffsetDateTime now) {
        PasswordSignInGuard.Failure failure = guard.fail(owner, address, now);
        return new Refused(failure.blocked() ? new SignInOutcome.Blocked() : new SignInOutcome.Failed(), failure);
    }

    // UC-011 BR-005: Every attempt checks a password, so its time does not show whether an account exists.
    private boolean passwordMatches(Optional<PasswordSignInMethod> method, String entered) {
        String password = entered == null ? "" : entered;
        boolean matches = passwordEncoder.matches(password,
                method.map(PasswordSignInMethod::passwordHash).orElse(standInPasswordHash));
        return method.isPresent() && matches;
    }

    // UC-011 step 6 for every sign-in method
    private SignInOutcome signIn(SignedInStaffUser account, boolean withoutSecondFactor, String browserIdentifier,
            String userAgent, OffsetDateTime now) {
        OffsetDateTime signedInAt = now.truncatedTo(ChronoUnit.SECONDS);
        String deviceIdentifier = knownDevices.identifier(browserIdentifier);
        long id = account.userAccountId();
        SignInOutcome.SignedIn signedIn = transactionTemplate.execute(status -> {
            pendingAssignmentClaim.claim(id, account.email(), now);
            securityAuditLogRepository.insert(SecurityAuditLogEntry.of(SecurityAuditEventType.SIGN_IN, id, id, null, null, now));
            userAccountRepository.setLastSignIn(id, signedInAt);
            // UC-011 BR-002: Every successful sign-in sets the count of its email address back to zero.
            guardRepository.removeFailures(account.email().toLowerCase(Locale.ROOT));
            // UC-049 BR-002: The Platform Host role gives access from the next sign-in after the grant.
            SignedInStaffUser staffUser = new SignedInStaffUser(id, account.name(), account.email(),
                    userAccountRepository.isPlatformHost(id), now);
            return activitySelection.signedIn(staffUser, deviceIdentifier, withoutSecondFactor);
        });
        knownDevices.recognise(signedIn.staffUser(), deviceIdentifier, userAgent, now);
        return signedIn;
    }
}
