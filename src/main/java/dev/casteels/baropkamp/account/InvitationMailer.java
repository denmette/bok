package dev.casteels.baropkamp.account;

import com.vaadin.flow.i18n.I18NProvider;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Sends Invitation emails through the Email Service, in Dutch (C-012). The texts come from the
 * translation files, so a translation needs no code change.
 */
@Component
class InvitationMailer {

    private static final ZoneId PLATFORM_ZONE = ZoneId.of("Europe/Brussels");
    private static final Locale DUTCH = Locale.of("nl");

    private final JavaMailSender mailSender;
    private final I18NProvider translations;
    private final String from;
    private final String baseUrl;

    InvitationMailer(JavaMailSender mailSender, I18NProvider translations,
            @Value("${baropkamp.mail.from}") String from, @Value("${baropkamp.base-url}") String baseUrl) {
        this.mailSender = mailSender;
        this.translations = translations;
        this.from = from;
        this.baseUrl = baseUrl;
    }

    /**
     * UC-009 step 6: hands the Invitation link to the Email Service, with the moment its link stops
     * being valid (NFR-009).
     * @throws MailException when the Email Service does not accept the email (UC-009 A3)
     */
    // UC-009 BR-002: The Invitation is written in Dutch.
    void sendInvitation(String name, String email, String token, OffsetDateTime expiresAt) {
        String link = baseUrl + "/invitation/" + token;
        // UC-009 BR-003: The email states the exact expiry moment, never a date alone.
        String moment = DateTimeFormatter.ofPattern(translations.getTranslation("invitation-email.moment", DUTCH), DUTCH)
                .format(expiresAt.atZoneSameInstant(PLATFORM_ZONE));
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject(translations.getTranslation("invitation-email.subject", DUTCH));
        message.setText(translations.getTranslation("invitation-email.text", DUTCH, name, link, moment));
        mailSender.send(message);
    }

    /**
     * UC-004 A1, A2, A7: the Invitation that names the Activity the person becomes Primary Supervisor of (OQ-182).
     * @throws MailException when the Email Service does not accept the email (OQ-183)
     */
    void sendPrimarySupervisorInvitation(String name, String email, String token, OffsetDateTime expiresAt,
            String activityName) {
        String link = baseUrl + "/invitation/" + token;
        String moment = DateTimeFormatter.ofPattern(translations.getTranslation("invitation-email.moment", DUTCH), DUTCH)
                .format(expiresAt.atZoneSameInstant(PLATFORM_ZONE));
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject(translations.getTranslation("appoint-primary.invitation-subject", DUTCH, activityName));
        message.setText(translations.getTranslation("appoint-primary.invitation-text", DUTCH, name, link, moment,
                activityName));
        mailSender.send(message);
    }

    /**
     * UC-004 step 6: tells the new Primary Supervisor which Activity they lead now (OQ-182).
     * @throws MailException when the Email Service does not accept the email (OQ-183)
     */
    void sendAppointed(String name, String email, String activityName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject(translations.getTranslation("appoint-primary.email-subject", DUTCH, activityName));
        message.setText(translations.getTranslation("appoint-primary.email-text", DUTCH, name, activityName,
                baseUrl + "/sign-in"));
        mailSender.send(message);
    }
}
