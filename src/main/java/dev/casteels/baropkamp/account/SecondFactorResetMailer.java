package dev.casteels.baropkamp.account;

import com.vaadin.flow.i18n.I18NProvider;
import dev.casteels.baropkamp.Platform;
import dev.casteels.baropkamp.email.EmailSender;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

/**
 * Sends the email of UC-051 BR-004 through the Email Service, in Dutch (C-012), with texts from the translation
 * files.
 */
@Component
class SecondFactorResetMailer {

    private final EmailSender emailSender;
    private final I18NProvider translations;
    private final String contactEmail;

    SecondFactorResetMailer(EmailSender emailSender, I18NProvider translations,
            @Value("${baropkamp.platform.contact-email}") String contactEmail) {
        this.emailSender = emailSender;
        this.translations = translations;
        this.contactEmail = contactEmail;
    }

    /**
     * UC-051 step 4: tells the person who reset the Second Factor, when, and what to do next (NFR-009).
     * @throws MailException when the Email Service does not accept the email (A5)
     */
    // UC-051 BR-004: Subject and text; for a Platform Host the next sign-in sets up a new Second Factor at once.
    void sendReset(String name, String email, String resetBy, OffsetDateTime resetAt, boolean platformHost) {
        String moment = DateTimeFormatter.ofPattern(
                translations.getTranslation("invitation-email.moment", Platform.LOCALE), Platform.LOCALE)
                .format(resetAt.atZoneSameInstant(Platform.ZONE));
        String text = translations.getTranslation(
                platformHost ? "second-factor-reset-email.text-platform-host" : "second-factor-reset-email.text",
                Platform.LOCALE, name, resetBy, moment, contactEmail);
        emailSender.send(email, translations.getTranslation("second-factor-reset-email.subject", Platform.LOCALE),
                text);
    }
}
