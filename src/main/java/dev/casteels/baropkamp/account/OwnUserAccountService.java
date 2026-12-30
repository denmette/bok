package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;
import dev.casteels.baropkamp.account.AccountChangeMailer.Change;
import dev.casteels.baropkamp.account.NewPasswordRefusedException.Reason;
import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.validation.annotation.Validated;

/**
 * UC-048 Manage Own User Account: the name and the sign-in methods of the signed-in Staff User. The email address
 * is changed through {@link EmailChangeService}; the Identity Providers follow with UC-050.
 */
@Service
@Validated
@Transactional(readOnly = true)
public class OwnUserAccountService {

    private static final int MIN_PASSWORD_LENGTH = 12;
    private static final String PASSWORD = "Password";
    private static final String PASSKEY = "Passkey";

    private final UserAccountRepository userAccountRepository;
    private final SignInMethodRepository signInMethodRepository;
    private final PasskeyCredentialRepository passkeyCredentialRepository;
    private final PasskeyUserRepository passkeyUserRepository;
    private final Passkeys passkeys;
    private final SecondFactorService secondFactorService;
    private final SecondFactorSecrets secondFactorSecrets;
    private final PasswordSignInGuard guard;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final AccountChangeMailer mailer;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public OwnUserAccountService(UserAccountRepository userAccountRepository,
            SignInMethodRepository signInMethodRepository, PasskeyCredentialRepository passkeyCredentialRepository,
            PasskeyUserRepository passkeyUserRepository, Passkeys passkeys, SecondFactorService secondFactorService,
            SecondFactorSecrets secondFactorSecrets, PasswordSignInGuard guard,
            SecurityAuditLogRepository securityAuditLogRepository,
            AccountChangeMailer mailer, PasswordEncoder passwordEncoder, TransactionTemplate transactionTemplate,
            Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.signInMethodRepository = signInMethodRepository;
        this.passkeyCredentialRepository = passkeyCredentialRepository;
        this.passkeyUserRepository = passkeyUserRepository;
        this.passkeys = passkeys;
        this.secondFactorService = secondFactorService;
        this.secondFactorSecrets = secondFactorSecrets;
        this.guard = guard;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.mailer = mailer;
        this.passwordEncoder = passwordEncoder;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /** UC-048 step 2: the name, email address and sign-in methods of the User Account. */
    public OwnUserAccount show(long userAccountId) {
        UserAccountSummary account = userAccountRepository.findById(userAccountId).orElseThrow();
        var password = signInMethodRepository.findEnabledPassword(userAccountId);
        return new OwnUserAccount(account.name(), account.email(), userAccountRepository.isPlatformHost(userAccountId),
                password.isPresent(), password.filter(PasswordSignInMethod::hasSecondFactor).isPresent(),
                passkeyCredentialRepository.findPasskeys(userAccountId),
                signInMethodRepository.countSignInMethods(userAccountId));
    }

    /** UC-048 BR-002: whether the Staff User signed in less than 10 minutes ago. */
    public boolean signedInRecently(SignedInStaffUser staffUser) {
        return RecentConfirmation.isRecent(staffUser.signedInAt(), OffsetDateTime.now(clock));
    }

    /**
     * UC-048 BR-002: the confirmation with the password and, when it has one, the code of its Second Factor.
     * @throws WrongPasswordException A11 when the password is wrong
     * @throws WrongVerificationCodeException A11 when the code is wrong
     * @throws PasswordSignInBlockedException A11 during a block of password sign-in (UC-011 A7)
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public RecentConfirmation confirmWithPassword(SignedInStaffUser staffUser, String password, String code) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        checkPasswordAndCode(staffUser.userAccountId(), password, code, now);
        return new RecentConfirmation(staffUser.userAccountId(), now);
    }

    /** UC-048 BR-002: the options a device confirms a Passkey with. */
    public PasskeyChallenge startPasskeyConfirmation() {
        return passkeys.startSignIn();
    }

    /**
     * UC-048 BR-002: the confirmation with a Passkey of the User Account.
     * @throws PasskeyNotConfirmedException A11 when it is no Passkey of the User Account or it did not confirm
     */
    @Transactional
    public RecentConfirmation confirmWithPasskey(SignedInStaffUser staffUser, PasskeyChallenge challenge,
            String credentialJson) {
        var answer = passkeys.readAnswer(credentialJson);
        // UC-048 BR-002: only a current sign-in method of the same User Account confirms
        if (passkeyCredentialRepository.findPasskey(answer.getRawId())
                .filter(method -> method.userAccountId() == staffUser.userAccountId() && method.enabled())
                .isEmpty()) {
            throw new PasskeyNotConfirmedException(new IllegalArgumentException("Not a Passkey of this account"));
        }
        passkeyCredentialRepository.setBackedUp(answer.getRawId(), passkeys.confirm(challenge, answer));
        return new RecentConfirmation(staffUser.userAccountId(), OffsetDateTime.now(clock));
    }

    /**
     * UC-048 steps 3–5: changes the password after the current password and code; A1 when one is wrong, A2 when
     * the new password is refused.
     * @throws PasswordSignInBlockedException A1 during a block of password sign-in (UC-011 A7)
     * @param userAgent what the browser reports about itself, for the change notification (BR-003)
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void changePassword(SignedInStaffUser staffUser, String currentPassword, String code, String newPassword,
            String repeatedPassword, String userAgent) {
        long id = staffUser.userAccountId();
        OffsetDateTime now = OffsetDateTime.now(clock);
        // UC-048 BR-002: A password change asks for the current password itself.
        PasswordSignInMethod method = checkPasswordAndCode(id, currentPassword, code, now);
        String hash = newPasswordHash(newPassword, repeatedPassword, method.passwordHash());
        transactionTemplate.executeWithoutResult(status -> {
            if (!signInMethodRepository.updatePassword(id, hash)) {
                throw new IllegalStateException("User Account " + id + " has no password");
            }
            audit(SecurityAuditEventType.PASSWORD_CHANGED, id, null, now);
        });
        notify(staffUser, Change.PASSWORD_CHANGED, now, userAgent);
    }

    /**
     * UC-048 A14: sets a first password for a User Account without one, after the recent confirmation.
     * @throws NewPasswordRefusedException A14 step 3
     * @throws RecentConfirmationRequiredException A11
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void setPassword(SignedInStaffUser staffUser, RecentConfirmation confirmation, String newPassword,
            String repeatedPassword, String userAgent) {
        long id = staffUser.userAccountId();
        OffsetDateTime now = OffsetDateTime.now(clock);
        RecentConfirmation.require(staffUser, confirmation, now);
        String hash = newPasswordHash(newPassword, repeatedPassword, null);
        transactionTemplate.executeWithoutResult(status -> {
            // UC-048 BR-001: a User Account without a password can set one (A14)
            if (signInMethodRepository.hasPassword(id)) {
                throw new IllegalStateException("User Account " + id + " has a password already");
            }
            signInMethodRepository.insertPassword(id, hash, null, now);
            audit(SecurityAuditEventType.SIGN_IN_METHOD_ADDED, id, PASSWORD, now);
        });
        notify(staffUser, Change.PASSWORD_SET, now, userAgent);
    }

    /** UC-048 A3, A15 step 1: a new secret for the Second Factor, after the recent confirmation. */
    public String newSecondFactorSecret(SignedInStaffUser staffUser, RecentConfirmation confirmation) {
        RecentConfirmation.require(staffUser, confirmation, OffsetDateTime.now(clock));
        return secondFactorService.newSecret();
    }

    /**
     * UC-048 A15: sets up the Second Factor of a password without one, as UC-046 steps 4–5 and A1.
     * @throws WrongVerificationCodeException UC-046 A1; nothing is stored
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void setUpSecondFactor(SignedInStaffUser staffUser, RecentConfirmation confirmation, String secret,
            String code, String userAgent) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        RecentConfirmation.require(staffUser, confirmation, now);
        // UC-048 A15 step 3: stored and recorded as UC-046 step 5 does
        secondFactorService.setUp(staffUser.userAccountId(), secret, code);
        notify(staffUser, Change.SECOND_FACTOR_SET_UP, now, userAgent);
    }

    /**
     * UC-048 A3: replaces the Second Factor; the new secret replaces the old one only when its code is right.
     * @throws WrongVerificationCodeException UC-046 A1; the old Second Factor stays
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void replaceSecondFactor(SignedInStaffUser staffUser, RecentConfirmation confirmation, String secret,
            String code, String userAgent) {
        long id = staffUser.userAccountId();
        OffsetDateTime now = OffsetDateTime.now(clock);
        RecentConfirmation.require(staffUser, confirmation, now);
        secondFactorService.verify(secret, code);
        transactionTemplate.executeWithoutResult(status -> {
            // UC-046 BR-002: The secret is stored only encrypted (C-024).
            if (!signInMethodRepository.replaceSecondFactor(id, secondFactorSecrets.encrypt(secret))) {
                throw new IllegalStateException("User Account " + id + " has no Second Factor");
            }
            audit(SecurityAuditEventType.SECOND_FACTOR_SET_UP, id, null, now);
        });
        notify(staffUser, Change.SECOND_FACTOR_REPLACED, now, userAgent);
    }

    /**
     * UC-048 A4: removes the Second Factor of the password.
     * @throws SecondFactorRequiredException A4 step 1 for a User Account with the Platform Host role
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void removeSecondFactor(SignedInStaffUser staffUser, RecentConfirmation confirmation, String userAgent) {
        long id = staffUser.userAccountId();
        OffsetDateTime now = OffsetDateTime.now(clock);
        // UC-048 BR-001: The Second Factor of a Platform Host can be replaced but not removed.
        if (userAccountRepository.isPlatformHost(id)) {
            throw new SecondFactorRequiredException();
        }
        RecentConfirmation.require(staffUser, confirmation, now);
        transactionTemplate.executeWithoutResult(status -> {
            if (!signInMethodRepository.removeSecondFactor(id)) {
                throw new IllegalStateException("User Account " + id + " has no Second Factor");
            }
            audit(SecurityAuditEventType.SECOND_FACTOR_REMOVED, id, null, now);
        });
        notify(staffUser, Change.SECOND_FACTOR_REMOVED, now, userAgent);
    }

    /** UC-048 A5 step 1: the options the device creates a Passkey with, after the recent confirmation. */
    public PasskeyRegistration startPasskey(SignedInStaffUser staffUser, RecentConfirmation confirmation) {
        RecentConfirmation.require(staffUser, confirmation, OffsetDateTime.now(clock));
        long id = staffUser.userAccountId();
        UserAccountSummary account = userAccountRepository.findById(id).orElseThrow();
        return passkeys.startRegistration(passkeyUserRepository.findUserHandle(id).orElseGet(passkeys::newUserHandle),
                account.email(), account.name());
    }

    /**
     * UC-048 A5 step 2: stores the Passkey the device created.
     * @throws PasskeyNotConfirmedException A13 when the answer of the device does not hold; nothing is stored
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void addPasskey(SignedInStaffUser staffUser, RecentConfirmation confirmation,
            PasskeyRegistration registration, String credentialJson, String userAgent) {
        long id = staffUser.userAccountId();
        OffsetDateTime now = OffsetDateTime.now(clock);
        RecentConfirmation.require(staffUser, confirmation, now);
        transactionTemplate.executeWithoutResult(status -> {
            passkeyUserRepository.storeUserHandle(id, registration.options().getUser().getId().toBase64UrlString());
            passkeys.register(registration, credentialJson);
            audit(SecurityAuditEventType.SIGN_IN_METHOD_ADDED, id, PASSKEY, now);
        });
        notify(staffUser, Change.PASSKEY_ADDED, now, userAgent);
    }

    /**
     * UC-048 A8: removes a Passkey of the User Account.
     * @param credentialId the identifier of the Passkey, as {@link AccountPasskey} names it
     * @throws LastSignInMethodException A8 step 1 when it is the last sign-in method
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void removePasskey(SignedInStaffUser staffUser, RecentConfirmation confirmation, String credentialId,
            String userAgent) {
        long id = staffUser.userAccountId();
        OffsetDateTime now = OffsetDateTime.now(clock);
        // UC-048 BR-001: A Passkey can be removed while the User Account keeps another sign-in method.
        if (signInMethodRepository.countSignInMethods(id) < 2) {
            throw new LastSignInMethodException();
        }
        RecentConfirmation.require(staffUser, confirmation, now);
        transactionTemplate.executeWithoutResult(status -> {
            if (!passkeyCredentialRepository.deletePasskey(id, credentialId)) {
                throw new LastSignInMethodException();
            }
            audit(SecurityAuditEventType.SIGN_IN_METHOD_REMOVED, id, PASSKEY, now);
        });
        notify(staffUser, Change.PASSKEY_REMOVED, now, userAgent);
    }

    /**
     * UC-048 A9: stores the name, checked as UC-009 A4 does; no confirmation, event or notification.
     * @return the sign-in with the new name
     */
    @Transactional
    public SignedInStaffUser changeName(SignedInStaffUser staffUser,
            // UC-009 A4: A missing name or one longer than 100 characters is refused.
            @NotBlank @Size(max = 100) String name) {
        String stripped = name.strip();
        userAccountRepository.updateName(staffUser.userAccountId(), stripped);
        return staffUser.renamed(stripped, staffUser.email());
    }

    /** What checking the current password and code gave: the method, or the refusal and the failure counted. */
    private record Check(PasswordSignInMethod method, BusinessRuleException refusal,
            PasswordSignInGuard.Failure failure) {
    }

    // UC-048 step 4: the current password, and the code when a Second Factor is set up (UC-046 BR-001)
    private PasswordSignInMethod checkPasswordAndCode(long userAccountId, String password, String code,
            OffsetDateTime now) {
        Optional<UserAccountSummary> account = userAccountRepository.findById(userAccountId);
        // UC-011 BR-002: counted per email address, ignoring upper and lower case
        String address = account.orElseThrow().email().toLowerCase(Locale.ROOT);
        // committed before the refusal is thrown, so that the failure counts
        Check check = transactionTemplate.execute(status -> {
            // UC-048 A1: During a block nothing is checked; the message of UC-011 A7 is shown.
            if (guard.blocked(account, address, now)) {
                return new Check(null, new PasswordSignInBlockedException(), null);
            }
            Optional<PasswordSignInMethod> method = signInMethodRepository.findEnabledPassword(userAccountId);
            BusinessRuleException wrong = method.isEmpty()
                    || !passwordEncoder.matches(password == null ? "" : password, method.get().passwordHash())
                    ? new WrongPasswordException()
                    : method.get().hasSecondFactor() && !SecondFactor.matches(
                            secondFactorSecrets.decrypt(method.get().encryptedSecondFactor()), code, now.toInstant())
                    ? new WrongVerificationCodeException() : null;
            if (wrong == null) {
                return new Check(method.get(), null, null);
            }
            // UC-048 A1: A wrong password or code counts toward the block of UC-011 BR-002.
            return new Check(null, wrong, guard.fail(account, address, now));
        });
        if (check.failure() != null) {
            guard.report(check.failure(), now);
        }
        if (check.refusal() != null) {
            throw check.refusal();
        }
        return check.method();
    }

    // UC-048 A2, A14 step 3: both entries the same and the password rule; NFR-012: only the Argon2id hash is kept
    private String newPasswordHash(String newPassword, String repeatedPassword, String currentHash) {
        String password = newPassword == null ? "" : newPassword;
        if (!password.equals(repeatedPassword)) {
            throw new NewPasswordRefusedException(Reason.ENTRIES_DIFFER);
        }
        // UC-048 BR-004: A new password has at least 12 characters.
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new NewPasswordRefusedException(Reason.TOO_SHORT);
        }
        // UC-048 BR-004: A new password differs from the current password.
        if (currentHash != null && passwordEncoder.matches(password, currentHash)) {
            throw new NewPasswordRefusedException(Reason.SAME_AS_CURRENT);
        }
        return passwordEncoder.encode(password);
    }

    // NFR-021: every change of a sign-in method is recorded, caused by the Staff User themselves
    private void audit(SecurityAuditEventType type, long id, String details, OffsetDateTime now) {
        securityAuditLogRepository.insert(SecurityAuditLogEntry.of(type, id, id, null, details, now));
    }

    // UC-048 BR-003: Every change of a sign-in method sends the change notification to the User Account.
    private void notify(SignedInStaffUser staffUser, Change change, OffsetDateTime now, String userAgent) {
        UserAccountSummary account = userAccountRepository.findById(staffUser.userAccountId()).orElseThrow();
        mailer.sendChangeNotification(account.name(), account.email(), change, null, now,
                mailer.deviceDescription(userAgent));
    }
}
