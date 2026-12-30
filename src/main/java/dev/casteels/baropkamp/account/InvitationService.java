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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.validation.annotation.Validated;

/**
 * UC-010 Complete User Account with a password, with or without a Second Factor. The Identity Provider (OQ-219)
 * and the Passkey are not built yet, and no Invitation of a Platform Bootstrap exists yet (UC-000).
 */
@Service
@Validated
@Transactional(readOnly = true)
public class InvitationService {

    private final InvitationRepository invitationRepository;
    private final UserAccountRepository userAccountRepository;
    private final SignInMethodRepository signInMethodRepository;
    private final PasswordSignInGuardRepository guardRepository;
    private final PendingAssignmentClaim pendingAssignmentClaim;
    private final ActivitySelection activitySelection;
    private final KnownDevices knownDevices;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final SecondFactorSecrets secondFactorSecrets;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public InvitationService(InvitationRepository invitationRepository, UserAccountRepository userAccountRepository,
            SignInMethodRepository signInMethodRepository, PasswordSignInGuardRepository guardRepository,
            PendingAssignmentClaim pendingAssignmentClaim, ActivitySelection activitySelection,
            KnownDevices knownDevices, SecurityAuditLogRepository securityAuditLogRepository,
            SecondFactorSecrets secondFactorSecrets, PasswordEncoder passwordEncoder,
            TransactionTemplate transactionTemplate, Clock clock) {
        this.invitationRepository = invitationRepository;
        this.userAccountRepository = userAccountRepository;
        this.signInMethodRepository = signInMethodRepository;
        this.guardRepository = guardRepository;
        this.pendingAssignmentClaim = pendingAssignmentClaim;
        this.activitySelection = activitySelection;
        this.knownDevices = knownDevices;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.secondFactorSecrets = secondFactorSecrets;
        this.passwordEncoder = passwordEncoder;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /**
     * UC-010 step 2: the User Account of a valid Invitation; A3 when it is no longer valid, A5 when the User
     * Account is disabled, A6 when the link matches no Invitation.
     */
    public OpenedInvitation open(String token) {
        return check(invitationRepository.findByTokenHash(InvitationToken.hash(token)), OffsetDateTime.now(clock));
    }

    private static OpenedInvitation check(Optional<InvitationOfAccount> invitation, OffsetDateTime now) {
        if (invitation.isEmpty()) {
            // UC-010 A6: an unknown link shows no name or email address
            return new OpenedInvitation.NoLongerValid();
        }
        InvitationOfAccount found = invitation.get();
        // UC-010 A5: An Invitation of a disabled User Account is refused.
        if (found.status() == UserAccountStatus.DISABLED) {
            return new OpenedInvitation.Disabled();
        }
        // UC-010 BR-001: Used once, only before its expiry moment, not replaced by a newer Invitation.
        if (!found.isValid(now)) {
            return new OpenedInvitation.NoLongerValid();
        }
        return new OpenedInvitation.Valid(found.name(), found.email());
    }

    /**
     * UC-010 A2 step 4 and steps 5–7: checks the Invitation again and only then stores the password and the
     * Second Factor, activates the User Account and its Pending Assignments, and signs the Staff User in.
     * @throws InvitationRefusedException A3 (or A5) when the check again fails; nothing is stored then
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public SignInOutcome.SignedIn completeWithPassword(@Valid CompleteWithPassword command) {
        // NFR-012: the password is stored only as an Argon2id hash; hashed before the transaction, as it is slow
        String passwordHash = passwordEncoder.encode(command.password());
        // UC-046 BR-002: The secret is stored only encrypted (C-024).
        String encryptedSecondFactor = command.secondFactorSecret() == null ? null
                : secondFactorSecrets.encrypt(command.secondFactorSecret());
        String deviceIdentifier = knownDevices.identifier(command.deviceIdentifier());
        OffsetDateTime now = OffsetDateTime.now(clock);
        return transactionTemplate.execute(status -> {
            Optional<InvitationOfAccount> invitation =
                    invitationRepository.lockByTokenHash(InvitationToken.hash(command.token()));
            // UC-010 BR-004: Nothing is stored before the check again of BR-001 passes (A3).
            if (!(check(invitation, now) instanceof OpenedInvitation.Valid)) {
                throw new InvitationRefusedException(check(invitation, now));
            }
            return complete(invitation.get(), passwordHash, encryptedSecondFactor, deviceIdentifier,
                    command.userAgent(), now);
        });
    }

    private SignInOutcome.SignedIn complete(InvitationOfAccount invitation, String passwordHash,
            String encryptedSecondFactor, String deviceIdentifier, String userAgent, OffsetDateTime now) {
        long id = invitation.userAccountId();
        OffsetDateTime moment = now.truncatedTo(ChronoUnit.SECONDS);
        signInMethodRepository.insertPassword(id, passwordHash, encryptedSecondFactor, now);
        if (encryptedSecondFactor != null) {
            // UC-010 step 5: Second Factor Set Up is recorded as UC-046 step 5 does (NFR-021)
            securityAuditLogRepository.insert(SecurityAuditLogEntry.of(SecurityAuditEventType.SECOND_FACTOR_SET_UP,
                    id, id, null, null, now));
        }
        if (!userAccountRepository.activate(id, moment)) {
            throw new IllegalStateException("User Account " + id + " is not invited");
        }
        invitationRepository.markUsed(invitation.id(), now);
        // UC-010 BR-003: Completing turns every Pending Assignment of the email address into an active role.
        pendingAssignmentClaim.claim(id, invitation.email(), now);
        // UC-010 step 7: the completion is a successful sign-in, as UC-011 step 6
        securityAuditLogRepository.insert(SecurityAuditLogEntry.of(SecurityAuditEventType.SIGN_IN, id, id, null,
                null, now));
        userAccountRepository.setLastSignIn(id, moment);
        // UC-011 BR-002: Every successful sign-in sets the count of its email address back to zero.
        guardRepository.removeFailures(invitation.email().toLowerCase(Locale.ROOT));
        // UC-011 BR-006: The device a User Account is completed on becomes known.
        knownDevices.completedOn(id, deviceIdentifier, userAgent, now);
        SignedInStaffUser staffUser = new SignedInStaffUser(id, invitation.name(), invitation.email(),
                userAccountRepository.isPlatformHost(id));
        // UC-010 step 8: no reminder of UC-011 A12 after completing; it comes at the next password sign-in
        return activitySelection.signedIn(staffUser, deviceIdentifier, false);
    }
}
