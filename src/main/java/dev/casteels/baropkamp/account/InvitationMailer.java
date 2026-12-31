package dev.casteels.baropkamp.account;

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
 * Sends Invitation emails through the Email Service, in Dutch (C-012). The texts come from the
 * translation files, so a translation needs no code change.
 */
@Component
class InvitationMailer {

    private final EmailSender emailSender;
    private final I18NProvider translations;
    private final String baseUrl;

    InvitationMailer(EmailSender emailSender, I18NProvider translations, @Value("${baropkamp.base-url}") String baseUrl) {
        this.emailSender = emailSender;
        this.translations = translations;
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
        String moment = DateTimeFormatter.ofPattern(translations.getTranslation("invitation-email.moment", Platform.LOCALE), Platform.LOCALE)
                .format(expiresAt.atZoneSameInstant(Platform.ZONE));
        emailSender.send(email, translations.getTranslation("invitation-email.subject", Platform.LOCALE), translations.getTranslation("invitation-email.text", Platform.LOCALE, name, link, moment),
                translations.getTranslation("invitation-email.button", Platform.LOCALE), link);
    }

    /**
     * UC-004 A1, A2, A7: the Invitation that names the Activity the person becomes Primary Supervisor of (BR-008).
     * @throws MailException when the Email Service does not accept the email (UC-004 A9)
     */
    void sendPrimarySupervisorInvitation(String name, String email, String token, OffsetDateTime expiresAt,
            String activityName) {
        String link = baseUrl + "/invitation/" + token;
        String moment = DateTimeFormatter.ofPattern(translations.getTranslation("invitation-email.moment", Platform.LOCALE), Platform.LOCALE)
                .format(expiresAt.atZoneSameInstant(Platform.ZONE));
        // UC-004 BR-008: the Invitation names the Activity and states the UC-009 BR-003 expiry
        emailSender.send(email, translations.getTranslation("appoint-primary.invitation-subject", Platform.LOCALE, activityName), translations.getTranslation("appoint-primary.invitation-text", Platform.LOCALE, name, link, moment,
                activityName), translations.getTranslation("invitation-email.button", Platform.LOCALE), link);
    }

    /**
     * UC-004 step 6: tells the new Primary Supervisor which Activity they lead now (UC-004 BR-008).
     * @throws MailException when the Email Service does not accept the email (UC-004 A9)
     */
    void sendAppointed(String name, String email, String activityName) {
        String link = baseUrl + "/sign-in";
        // UC-004 BR-008: the appointment email names the Activity, in Dutch
        emailSender.send(email, translations.getTranslation("appoint-primary.email-subject", Platform.LOCALE, activityName), translations.getTranslation("appoint-primary.email-text", Platform.LOCALE, name, activityName,
                link), translations.getTranslation("appoint-primary.email-button", Platform.LOCALE), link);
    }
}
