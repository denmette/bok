package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.activity.PendingAssignmentClaim;
import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import dev.casteels.baropkamp.notification.NotificationRepository;
import jakarta.validation.Valid;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.validation.annotation.Validated;

/**
 * UC-010 Complete User Account with a Passkey, or with a password with or without a Second Factor. The Identity
 * Provider (OQ-219) is not built yet, and no Invitation of a Platform Bootstrap exists yet (UC-000).
 */
@Service
@Validated
@Transactional(readOnly = true)
public class InvitationService {

    private final InvitationRepository invitationRepository;
    private final UserAccountRepository userAccountRepository;
    private final SignInMethodRepository signInMethodRepository;
    private final PasswordSignInGuardRepository guardRepository;
    private final NotificationRepository notificationRepository;
    private final PendingAssignmentClaim pendingAssignmentClaim;
    private final ActivitySelection activitySelection;
    private final KnownDevices knownDevices;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final SecondFactorSecrets secondFactorSecrets;
    private final Passkeys passkeys;
    private final PasskeyUserRepository passkeyUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordRule passwordRule;
    private final RecoveryCodes recoveryCodes;
    private final PasskeyCredentialRepository passkeyCredentialRepository;
    private final SignInMailer signInMailer;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public InvitationService(InvitationRepository invitationRepository, UserAccountRepository userAccountRepository,
            SignInMethodRepository signInMethodRepository, PasswordSignInGuardRepository guardRepository,
            NotificationRepository notificationRepository, PendingAssignmentClaim pendingAssignmentClaim, ActivitySelection activitySelection,
            KnownDevices knownDevices, SecurityAuditLogRepository securityAuditLogRepository,
            SecondFactorSecrets secondFactorSecrets, Passkeys passkeys, PasskeyUserRepository passkeyUserRepository,
            PasswordEncoder passwordEncoder, PasswordRule passwordRule, RecoveryCodes recoveryCodes,
            PasskeyCredentialRepository passkeyCredentialRepository, SignInMailer signInMailer,
            TransactionTemplate transactionTemplate, Clock clock) {
        this.invitationRepository = invitationRepository;
        this.userAccountRepository = userAccountRepository;
        this.signInMethodRepository = signInMethodRepository;
        this.guardRepository = guardRepository;
        this.notificationRepository = notificationRepository;
        this.pendingAssignmentClaim = pendingAssignmentClaim;
        this.activitySelection = activitySelection;
        this.knownDevices = knownDevices;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.secondFactorSecrets = secondFactorSecrets;
        this.passkeys = passkeys;
        this.passkeyUserRepository = passkeyUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.passwordRule = passwordRule;
        this.recoveryCodes = recoveryCodes;
        this.passkeyCredentialRepository = passkeyCredentialRepository;
        this.signInMailer = signInMailer;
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
        // UC-010 BR-002: A User Account granted the Platform Host role while invited needs a Second Factor.
        return new OpenedInvitation.Valid(found.name(), found.email(), found.platformHost());
    }

    /**
     * UC-010 A2 step 1: checks the chosen password against the password rule of UC-048 BR-004, for a User Account
     * without a current password.
     * @throws NewPasswordRefusedException when the password is too short or known from a data leak
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void checkPassword(String password) {
        // UC-048 BR-004: at least 12 characters and not known from a data leak; no current password
        passwordRule.check(password, null);
    }

    /**
     * UC-010 A2 step 4 and steps 5–7: checks the Invitation again and only then stores the password and the
     * Second Factor with its Recovery Codes, activates the User Account and its Pending Assignments, and signs
     * the Staff User in.
     * @return the sign-in, and the Recovery Codes to show once in step 8; none without a Second Factor
     * @throws InvitationRefusedException A3 (or A5) when the check again fails; nothing is stored then
     * @throws SecondFactorRequiredException BR-002 when a Platform Host chose no Second Factor; nothing is stored
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public CompletedWithPassword completeWithPassword(@Valid CompleteWithPassword command) {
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
            long id = invitation.get().userAccountId();
            // UC-010 BR-002: A password of a Platform Host is completed only with a Second Factor.
            if (invitation.get().platformHost() && encryptedSecondFactor == null) {
                throw new SecondFactorRequiredException();
            }
            signInMethodRepository.insertPassword(id, passwordHash, encryptedSecondFactor, now);
            List<String> codes = List.of();
            if (encryptedSecondFactor != null) {
                // UC-010 step 5: Second Factor Set Up is recorded as UC-046 step 5 does (NFR-021)
                securityAuditLogRepository.insert(SecurityAuditLogEntry.of(
                        SecurityAuditEventType.SECOND_FACTOR_SET_UP, id, id, null, null, now));
                // UC-046 BR-004: Every Second Factor comes with 10 Recovery Codes.
                codes = recoveryCodes.newSet(id, now);
            }
            return new CompletedWithPassword(complete(invitation.get(), deviceIdentifier, command.userAgent(), now),
                    codes);
        });
    }

    /**
     * UC-010 step 4: the options the device registers a Passkey with, for the User Account of a valid
     * Invitation, with the suggested name of UC-048 BR-007. Nothing is stored: a new user handle comes with the
     * options and is stored in step 5 (BR-004).
     * @param userAgent what the browser reports about itself
     * @throws InvitationRefusedException A3, A5 or A6 when the Invitation is no longer valid
     */
    public PasskeyRegistration startPasskey(String token, String userAgent) {
        Optional<InvitationOfAccount> invitation = invitationRepository.findByTokenHash(InvitationToken.hash(token));
        OpenedInvitation opened = check(invitation, OffsetDateTime.now(clock));
        if (!(opened instanceof OpenedInvitation.Valid)) {
            throw new InvitationRefusedException(opened);
        }
        long id = invitation.get().userAccountId();
        return passkeys.startRegistration(
                passkeyUserRepository.findUserHandle(id).orElseGet(passkeys::newUserHandle),
                invitation.get().email(), invitation.get().name(),
                // UC-048 BR-007: suggested as the browser and operating system, as UC-011 BR-007 names them
                signInMailer.deviceDescription(userAgent));
    }

    /**
     * UC-010 steps 5–7: checks the Invitation again and only then stores the Passkey the device
     * registered, activates the User Account and its Pending Assignments, and signs the Staff User in.
     * @throws InvitationRefusedException A3 (or A5) when the check again fails; nothing is stored then
     * @throws PasskeyNotConfirmedException A4 when the registration of the device does not hold; nothing is
     *     stored then
     * @throws PasskeyNameRefusedException step 4 when the name breaks UC-048 BR-007; nothing is stored then
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public SignInOutcome.SignedIn completeWithPasskey(@Valid CompleteWithPasskey command) {
        // UC-010 step 4: the name is checked as UC-048 BR-007 says, and the Passkey stays aside until it is valid
        String name = PasskeyNameRefusedException.check(command.passkeyName());
        String deviceIdentifier = knownDevices.identifier(command.deviceIdentifier());
        OffsetDateTime now = OffsetDateTime.now(clock);
        return transactionTemplate.execute(status -> {
            Optional<InvitationOfAccount> invitation =
                    invitationRepository.lockByTokenHash(InvitationToken.hash(command.token()));
            // UC-010 BR-004: Nothing is stored before the check again of BR-001 passes (A3).
            if (!(check(invitation, now) instanceof OpenedInvitation.Valid)) {
                throw new InvitationRefusedException(check(invitation, now));
            }
            // UC-010 BR-004: the user handle and the Passkey kept aside are stored only now
            passkeyUserRepository.storeUserHandle(invitation.get().userAccountId(),
                    command.registration().options().getUser().getId().toBase64UrlString());
            String credentialId = passkeys.register(command.registration(), command.credentialJson(), name);
            // UC-010 step 7: the moment the Passkey was last used, as UC-011 step 6
            passkeyCredentialRepository.setLastUsed(credentialId, now.truncatedTo(ChronoUnit.SECONDS));
            return complete(invitation.get(), deviceIdentifier, command.userAgent(), now);
        });
    }

    // UC-010 steps 5–7 after the sign-in method is stored
    private SignInOutcome.SignedIn complete(InvitationOfAccount invitation, String deviceIdentifier,
            String userAgent, OffsetDateTime now) {
        long id = invitation.userAccountId();
        OffsetDateTime moment = now.truncatedTo(ChronoUnit.SECONDS);
        if (!userAccountRepository.activate(id, moment)) {
            throw new IllegalStateException("User Account " + id + " is not invited");
        }
        invitationRepository.markUsed(invitation.id(), now);
        // UC-010 BR-003: Completing turns every Pending Assignment of the email address into an active role.
        pendingAssignmentClaim.claim(id, invitation.email(), now);
        if (invitation.platformHost()) {
            // UC-049 BR-001: The role granted while invited takes effect on completion (step 6).
            securityAuditLogRepository.insert(SecurityAuditLogEntry.of(SecurityAuditEventType.ROLE_CHANGE, id, id,
                    null, PlatformHostRoleService.PLATFORM_HOST_ROLE, now));
            // UC-049 BR-004: The new Platform Host receives a copy of every open Platform-Level Notification.
            notificationRepository.copyOpenPlatformLevel(id);
        }
        // UC-010 step 7: the completion is a successful sign-in, as UC-011 step 6
        securityAuditLogRepository.insert(SecurityAuditLogEntry.of(SecurityAuditEventType.SIGN_IN, id, id, null,
                null, now));
        userAccountRepository.setLastSignIn(id, moment);
        // UC-011 BR-002: Every successful sign-in sets the count of its email address back to zero.
        guardRepository.removeFailures(invitation.email().toLowerCase(Locale.ROOT));
        // UC-011 BR-006: The device a User Account is completed on becomes known.
        knownDevices.completedOn(id, deviceIdentifier, userAgent, now);
        SignedInStaffUser staffUser = new SignedInStaffUser(id, invitation.name(), invitation.email(),
                userAccountRepository.isPlatformHost(id), now);
        // UC-010 step 8: no reminder of UC-011 A12 after completing; it comes at the next password sign-in
        return activitySelection.signedIn(staffUser, deviceIdentifier, false);
    }
}
