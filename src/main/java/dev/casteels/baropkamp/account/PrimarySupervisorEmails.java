package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.notification.NotificationRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * UC-004 step 6: the emails of an appointment, sent after it is stored. A refused email keeps the appointment
 * (UC-004 A9); an Invitation is recorded only once its email was accepted.
 */
@Component
public class PrimarySupervisorEmails {

    private static final Logger LOG = LoggerFactory.getLogger(PrimarySupervisorEmails.class);

    private final InvitationMailer mailer;
    private final Invitations invitations;
    private final NotificationRepository notificationRepository;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public PrimarySupervisorEmails(InvitationMailer mailer, Invitations invitations,
            NotificationRepository notificationRepository, TransactionTemplate transactionTemplate, Clock clock) {
        this.mailer = mailer;
        this.invitations = invitations;
        this.notificationRepository = notificationRepository;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /** UC-004 step 6: the email to an appointed active User Account; true when the Email Service accepted it. */
    public boolean sendAppointed(long notificationId, UserAccountSummary account, String activityName) {
        try {
            mailer.sendAppointed(account.name(), account.email(), activityName);
        }
        catch (MailException ex) {
            // UC-004 A9: The appointment stays; the Platform Host sees that the email was not sent.
            LOG.warn("Appointment email for User Account {} was not sent", account.id(), ex);
            return false;
        }
        transactionTemplate.executeWithoutResult(status ->
                notificationRepository.markEmailSent(notificationId, OffsetDateTime.now(clock)));
        return true;
    }

    /** UC-004 A1, A2, A7: the Invitation for the Primary Supervisor role; true when the Email Service accepted it. */
    public boolean sendInvitation(UserAccountSummary account, String activityName) {
        return invitations.hand(account, (token, expiresAt) -> mailer.sendPrimarySupervisorInvitation(
                account.name(), account.email(), token, expiresAt, activityName));
    }
}
