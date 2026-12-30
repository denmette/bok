package dev.casteels.baropkamp.account;

import com.vaadin.flow.i18n.I18NProvider;
import dev.casteels.baropkamp.Platform;
import dev.casteels.baropkamp.email.EmailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

/**
 * Sends the email of UC-049 BR-003 through the Email Service, in Dutch (C-012), with texts from the translation
 * files.
 */
@Component
class PlatformHostRoleMailer {

    private final EmailSender emailSender;
    private final I18NProvider translations;
    private final String contactEmail;

    PlatformHostRoleMailer(EmailSender emailSender, I18NProvider translations,
            @Value("${baropkamp.platform.contact-email}") String contactEmail) {
        this.emailSender = emailSender;
        this.translations = translations;
        this.contactEmail = contactEmail;
    }

    /**
     * UC-049 step 4: tells the person who granted the role and when it gives access (NFR-009).
     * @throws MailException when the Email Service does not accept the email (A5)
     */
    // UC-049 BR-003: Subject and text; for an invited User Account the access follows the Invitation.
    void sendGranted(String email, String grantedBy, boolean invited) {
        String text = translations.getTranslation(
                invited ? "platform-host-email.text-invited" : "platform-host-email.text", Platform.LOCALE,
                grantedBy, contactEmail);
        emailSender.send(email, translations.getTranslation("platform-host-email.subject", Platform.LOCALE), text);
    }
}
