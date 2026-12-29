package dev.casteels.baropkamp.booking;

import com.vaadin.flow.i18n.I18NProvider;
import dev.casteels.baropkamp.Platform;
import dev.casteels.baropkamp.email.EmailSender;
import java.util.Locale;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

/**
 * UC-002 step 7: the decision on an Activity Registration Request, by email and as notification text.
 */
@Component
class DecisionMailer {

    /** Entity: NOTIFICATION.message holds at most 500 characters. */
    static final int NOTIFICATION_LENGTH = 500;

    private final EmailSender emailSender;
    private final I18NProvider translations;

    DecisionMailer(EmailSender emailSender, I18NProvider translations) {
        this.emailSender = emailSender;
        this.translations = translations;
    }

    /**
     * Hands the decision and its explanation to the Email Service.
     * @throws MailException when the Email Service does not accept the email (UC-002 A4)
     */
    // UC-002 BR-001: The Requester receives the explanation with the decision.
    // UC-002 BR-004: The decision email in Dutch, with the subject and text of BR-004.
    void sendDecision(String contactEmail, String activityName, boolean approved, String explanation) {
        emailSender.send(contactEmail, text("decision-email.subject", approved, activityName), text("decision-email.text", approved, activityName, explanation));
    }

    /**
     * The notification text of the decision, shortened with "…" to the length a notification holds.
     */
    String notification(String activityName, boolean approved, String explanation) {
        String message = text("decision-notification.text", approved, activityName, explanation);
        // UC-002 BR-004: A notification over 500 characters is shortened to 500 characters ending in "…".
        return message.length() <= NOTIFICATION_LENGTH ? message
                : message.substring(0, NOTIFICATION_LENGTH - 1) + "…";
    }

    private String text(String key, boolean approved, Object... parameters) {
        return translations.getTranslation(key + (approved ? ".approved" : ".rejected"), Platform.LOCALE, parameters);
    }
}
