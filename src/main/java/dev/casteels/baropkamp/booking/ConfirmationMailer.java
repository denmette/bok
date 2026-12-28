package dev.casteels.baropkamp.booking;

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
 * Sends the confirmation email of an Activity Registration Request through the Email Service, in Dutch
 * (C-012), with the texts of the translation files.
 */
@Component
class ConfirmationMailer {

    static final String CONFIRMATION_PATH = "/activity-registration-request/confirm/";

    private static final ZoneId PLATFORM_ZONE = ZoneId.of("Europe/Brussels");
    private static final Locale DUTCH = Locale.of("nl");

    private final JavaMailSender mailSender;
    private final I18NProvider translations;
    private final String from;
    private final String baseUrl;

    ConfirmationMailer(JavaMailSender mailSender, I18NProvider translations,
            @Value("${baropkamp.mail.from}") String from, @Value("${baropkamp.base-url}") String baseUrl) {
        this.mailSender = mailSender;
        this.translations = translations;
        this.from = from;
        this.baseUrl = baseUrl;
    }

    /**
     * UC-001 step 5: hands the confirmation link to the Email Service.
     * @throws MailException when the Email Service does not accept the email (UC-001 A4)
     */
    // UC-001 BR-004: The confirmation email has the text of the specification, in Dutch.
    void sendConfirmation(String contactEmail, String activityName, String token, OffsetDateTime expiresAt) {
        String link = baseUrl + CONFIRMATION_PATH + token;
        String moment = DateTimeFormatter
                .ofPattern(translations.getTranslation("confirmation-email.moment", DUTCH), DUTCH)
                .format(expiresAt.atZoneSameInstant(PLATFORM_ZONE));
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(contactEmail);
        message.setSubject(translations.getTranslation("confirmation-email.subject", DUTCH));
        message.setText(translations.getTranslation("confirmation-email.text", DUTCH, activityName, moment, link));
        mailSender.send(message);
    }
}
