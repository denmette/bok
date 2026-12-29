package dev.casteels.baropkamp.booking;

import com.vaadin.flow.i18n.I18NProvider;
import dev.casteels.baropkamp.Platform;
import dev.casteels.baropkamp.email.EmailSender;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

/**
 * Sends the confirmation email of an Activity Registration Request through the Email Service, in Dutch
 * (C-012), with the texts of the translation files.
 */
@Component
class ConfirmationMailer {

    static final String CONFIRMATION_PATH = "/activity-registration-request/confirm/";

    private final EmailSender emailSender;
    private final I18NProvider translations;
    private final String baseUrl;

    ConfirmationMailer(EmailSender emailSender, I18NProvider translations, @Value("${baropkamp.base-url}") String baseUrl) {
        this.emailSender = emailSender;
        this.translations = translations;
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
                .ofPattern(translations.getTranslation("confirmation-email.moment", Platform.LOCALE), Platform.LOCALE)
                .format(expiresAt.atZoneSameInstant(Platform.ZONE));
        emailSender.send(contactEmail, translations.getTranslation("confirmation-email.subject", Platform.LOCALE), translations.getTranslation("confirmation-email.text", Platform.LOCALE, activityName, moment, link),
                translations.getTranslation("confirmation-email.button", Platform.LOCALE), link);
    }
}
