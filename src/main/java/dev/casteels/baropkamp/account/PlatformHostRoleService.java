package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.audit.SecurityAuditEventType;
import dev.casteels.baropkamp.audit.SecurityAuditLogEntry;
import dev.casteels.baropkamp.audit.SecurityAuditLogRepository;
import dev.casteels.baropkamp.notification.NotificationRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * UC-049 Grant Platform Host Role.
 */
@Service
@Transactional(readOnly = true)
public class PlatformHostRoleService {

    /** The role as the Security Audit Log records a Role Change of it. */
    static final String PLATFORM_HOST_ROLE = "Platform Host";

    private static final Logger LOG = LoggerFactory.getLogger(PlatformHostRoleService.class);

    private final UserAccountRepository userAccountRepository;
    private final NotificationRepository notificationRepository;
    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final PlatformHostRoleMailer mailer;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public PlatformHostRoleService(UserAccountRepository userAccountRepository,
            NotificationRepository notificationRepository, SecurityAuditLogRepository securityAuditLogRepository,
            PlatformHostRoleMailer mailer, TransactionTemplate transactionTemplate, Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.notificationRepository = notificationRepository;
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.mailer = mailer;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /** UC-049 step 1: the User Accounts whose name or email address contains the search term. */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    public List<UserAccountSummary> search(String term, int offset, int limit) {
        return userAccountRepository.search(term, offset, limit);
    }

    @PreAuthorize("hasRole('PLATFORM_HOST')")
    public int count(String term) {
        return userAccountRepository.count(term);
    }

    /**
     * UC-049 step 2: the User Account to confirm the grant for; A1 when it is invited.
     * @throws NotEligibleForPlatformHostException A2
     * @throws AlreadyPlatformHostException A3
     */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    public PlatformHostCandidate check(long userAccountId) {
        return candidate(userAccountId);
    }

    /**
     * UC-049 steps 4–5: grants the role, records the Role Change, copies the open Platform-Level Notifications for
     * an active User Account and hands the email to the Email Service; A5 when it does not accept it.
     * @throws NotEligibleForPlatformHostException A2, when the User Account changed since step 2
     * @throws AlreadyPlatformHostException A3, when the User Account changed since step 2
     */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public GrantedPlatformHostRole grant(long userAccountId, long platformHostId) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        PlatformHostCandidate granted = transactionTemplate.execute(status -> {
            PlatformHostCandidate candidate = candidate(userAccountId);
            if (!userAccountRepository.grantPlatformHost(userAccountId)) {
                // changed in the meantime: the check again names the reason
                candidate(userAccountId);
                throw new IllegalStateException("User Account " + userAccountId + " cannot become Platform Host");
            }
            securityAuditLogRepository.insert(SecurityAuditLogEntry.of(SecurityAuditEventType.ROLE_CHANGE,
                    userAccountId, platformHostId, null, PLATFORM_HOST_ROLE, now));
            // UC-049 BR-004: An active User Account receives the open Platform-Level Notifications at once (A1).
            if (!candidate.invited()) {
                notificationRepository.copyOpenPlatformLevel(userAccountId);
            }
            return candidate;
        });
        String grantedBy = userAccountRepository.findById(platformHostId).orElseThrow().name();
        try {
            mailer.sendGranted(granted.email(), grantedBy, granted.invited());
        }
        catch (MailException ex) {
            // UC-049 A5: The role stays granted and the Role Change recorded.
            LOG.warn("Platform Host email for User Account {} was not sent", userAccountId, ex);
            return new GrantedPlatformHostRole(granted.name(), false);
        }
        return new GrantedPlatformHostRole(granted.name(), true);
    }

    private PlatformHostCandidate candidate(long userAccountId) {
        UserAccountSummary account = userAccountRepository.findById(userAccountId)
                .orElseThrow(NotEligibleForPlatformHostException::new);
        // UC-049 BR-001: Only an active or invited User Account can receive the Platform Host role.
        if (account.status() != UserAccountStatus.ACTIVE && account.status() != UserAccountStatus.INVITED) {
            throw new NotEligibleForPlatformHostException();
        }
        // UC-049 A3: A Platform Host already has the role; nothing changes.
        if (userAccountRepository.isPlatformHost(userAccountId)) {
            throw new AlreadyPlatformHostException(account.name());
        }
        return new PlatformHostCandidate(account.id(), account.name(), account.email(),
                account.status() == UserAccountStatus.INVITED);
    }
}
