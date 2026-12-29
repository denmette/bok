package dev.casteels.baropkamp.booking;

import com.vaadin.flow.i18n.I18NProvider;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * UC-002 step 7: the decision on an Activity Registration Request, by email and as notification text.
 */
@Component
class DecisionMailer {

    /** Entity: NOTIFICATION.message holds at most 500 characters. */
    static final int NOTIFICATION_LENGTH = 500;

    private static final Locale DUTCH = Locale.of("nl");

    private final JavaMailSender mailSender;
    private final I18NProvider translations;
    private final String from;

    DecisionMailer(JavaMailSender mailSender, I18NProvider translations,
            @Value("${baropkamp.mail.from}") String from) {
        this.mailSender = mailSender;
        this.translations = translations;
        this.from = from;
    }

    /**
     * Hands the decision and its explanation to the Email Service.
     * @throws MailException when the Email Service does not accept the email (OQ-172)
     */
    // UC-002 BR-001: The Requester receives the explanation with the decision; text of OQ-170.
    void sendDecision(String contactEmail, String activityName, boolean approved, String explanation) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(contactEmail);
        message.setSubject(text("decision-email.subject", approved, activityName));
        message.setText(text("decision-email.text", approved, activityName, explanation));
        mailSender.send(message);
    }

    /**
     * The notification text of the decision, shortened with "…" to the length a notification holds.
     */
    String notification(String activityName, boolean approved, String explanation) {
        String message = text("decision-notification.text", approved, activityName, explanation);
        return message.length() <= NOTIFICATION_LENGTH ? message
                : message.substring(0, NOTIFICATION_LENGTH - 1) + "…";
    }

    private String text(String key, boolean approved, Object... parameters) {
        return translations.getTranslation(key + (approved ? ".approved" : ".rejected"), DUTCH, parameters);
    }
}
