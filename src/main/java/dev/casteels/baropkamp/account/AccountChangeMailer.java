package dev.casteels.baropkamp.account;

import com.vaadin.flow.i18n.I18NProvider;
import dev.casteels.baropkamp.Platform;
import dev.casteels.baropkamp.email.EmailSender;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

/**
 * Sends the emails of UC-048 Manage Own User Account through the Email Service, in Dutch (C-012), with texts from
 * the translation files: the change notification (BR-003) and the confirmation link of a new email address (BR-005).
 */
@Component
class AccountChangeMailer {

    /** What changed, as the change notification names it; the key of its text in the translation files. */
    enum Change {
        PASSWORD_CHANGED, PASSWORD_SET, SECOND_FACTOR_SET_UP, SECOND_FACTOR_REPLACED, SECOND_FACTOR_REMOVED,
        PASSKEY_ADDED, PASSKEY_REMOVED, EMAIL_CHANGED, RECOVERY_CODES_REPLACED
    }

    private static final Logger LOG = LoggerFactory.getLogger(AccountChangeMailer.class);

    private final EmailSender emailSender;
    private final SignInMailer signInMailer;
    private final I18NProvider translations;
    private final String baseUrl;

    AccountChangeMailer(EmailSender emailSender, SignInMailer signInMailer, I18NProvider translations,
            @Value("${baropkamp.base-url}") String baseUrl) {
        this.emailSender = emailSender;
        this.signInMailer = signInMailer;
        this.translations = translations;
        this.baseUrl = baseUrl;
    }

    /**
     * UC-048 BR-003: names what changed, when, from which device, and what to do when it was not the Staff User
     * (NFR-009). When the Email Service does not accept it, the change stays, as in UC-011 A10.
     * @param detail the new email address for {@link Change#EMAIL_CHANGED}, otherwise null
     * @param deviceDescription the device that requested the change, as {@link #deviceDescription} names it
     */
    void sendChangeNotification(String name, String email, Change change, String detail, OffsetDateTime changedAt,
            String deviceDescription) {
        String what = translations.getTranslation("account-change." + change.name(), Platform.LOCALE, detail);
        try {
            emailSender.send(email, translations.getTranslation("account-change-email.subject", Platform.LOCALE),
                    translations.getTranslation("account-change-email.text", Platform.LOCALE, name, what,
                            moment(changedAt), deviceDescription));
        }
        catch (MailException ex) {
            LOG.warn("Change notification {} was not sent", change, ex);
        }
    }

    /** UC-048 BR-003: the device that requested a change, described as in UC-011 BR-007. */
    String deviceDescription(String userAgent) {
        return signInMailer.deviceDescription(userAgent);
    }

    /**
     * UC-048 A10 step 3: the confirmation link to the new email address, with the moment it stops being valid.
     * @throws MailException when the Email Service does not accept it (A16)
     */
    void sendEmailConfirmation(String name, String newEmail, String token, OffsetDateTime expiresAt) {
        String link = baseUrl + "/account/email/" + token;
        emailSender.send(newEmail, translations.getTranslation("email-change-email.subject", Platform.LOCALE),
                translations.getTranslation("email-change-email.text", Platform.LOCALE, name, moment(expiresAt), link),
                translations.getTranslation("email-change-email.button", Platform.LOCALE), link);
    }

    // UC-048 BR-006: the moment as in the notification of UC-011 BR-007, to the second, in Europe/Brussels
    private String moment(OffsetDateTime at) {
        return DateTimeFormatter.ofPattern(translations.getTranslation("invitation-email.moment", Platform.LOCALE),
                Platform.LOCALE).format(at.atZoneSameInstant(Platform.ZONE));
    }
}
