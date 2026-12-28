package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.notification.NotificationRepository;
import dev.casteels.baropkamp.notification.NotificationType;
import java.time.Clock;
import java.time.OffsetDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Reports a block of password sign-in to every Platform Host (UC-011 A7 step 2), after the attempt was answered.
 */
@Component
class BlockReporter {

    private static final Logger LOG = LoggerFactory.getLogger(BlockReporter.class);

    private final UserAccountRepository userAccountRepository;
    private final NotificationRepository notificationRepository;
    private final SignInMailer signInMailer;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    BlockReporter(UserAccountRepository userAccountRepository, NotificationRepository notificationRepository,
            SignInMailer signInMailer, TransactionTemplate transactionTemplate, Clock clock) {
        this.userAccountRepository = userAccountRepository;
        this.notificationRepository = notificationRepository;
        this.signInMailer = signInMailer;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /**
     * Adds the acknowledgement-only Platform-Level Notification for every active Platform Host, then hands each
     * the email; the notification stands when the Email Service does not accept the email.
     */
    // UC-011 BR-005: Reported after the answer, so the answer time does not show that the account exists.
    @Async
    public void report(String name, OffsetDateTime blockedAt) {
        String text = signInMailer.blockReportText(name, blockedAt);
        record Copy(long notificationId, String email) {
        }
        var copies = transactionTemplate.execute(status -> {
            long group = notificationRepository.nextGroup();
            return userAccountRepository.findActivePlatformHosts().stream()
                    .map(host -> new Copy(notificationRepository.insertPlatformLevelAcknowledgement(host.id(),
                            NotificationType.SIGN_IN_BLOCKED, text, group, blockedAt), host.email()))
                    .toList();
        });
        for (Copy copy : copies) {
            try {
                signInMailer.sendBlockReport(copy.email(), text);
                notificationRepository.markEmailSent(copy.notificationId(), OffsetDateTime.now(clock));
            }
            catch (MailException ex) {
                // UC-011 A7: the notification stands also when the Email Service does not accept the email
                LOG.warn("Block report email for notification {} was not sent", copy.notificationId(), ex);
            }
        }
    }
}
