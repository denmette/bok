package dev.casteels.baropkamp.account;

import com.vaadin.flow.i18n.I18NProvider;
import dev.casteels.baropkamp.Platform;
import dev.casteels.baropkamp.email.EmailSender;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

/**
 * Sends the emails of sign-in through the Email Service, in Dutch (C-012), with texts from the translation files.
 */
@Component
class SignInMailer {

    private static final Logger LOG = LoggerFactory.getLogger(SignInMailer.class);

    private final EmailSender emailSender;
    private final I18NProvider translations;

    SignInMailer(EmailSender emailSender, I18NProvider translations) {
        this.emailSender = emailSender;
        this.translations = translations;
    }

    /**
     * UC-011 A5: the sign-in notification of a new device.
     * @throws MailException when the Email Service does not accept it (A10)
     */
    // UC-011 BR-007: Subject and text of the sign-in notification.
    void sendSignInNotification(String name, String email, OffsetDateTime signedInAt, String device) {
        emailSender.send(email, translations.getTranslation("sign-in-email.subject", Platform.LOCALE),
                translations.getTranslation("sign-in-email.text", Platform.LOCALE, name, moment(signedInAt), device));
    }

    /**
     * UC-011 A14 step 3: the Recovery Code notification; when the Email Service does not accept it, the sign-in
     * goes on.
     */
    // UC-011 BR-011: Subject and text of the Recovery Code notification, with the unused codes left.
    void sendRecoveryCodeNotification(String name, String email, OffsetDateTime usedAt, String device,
            int unused) {
        try {
            emailSender.send(email, translations.getTranslation("recovery-code-email.subject", Platform.LOCALE),
                    translations.getTranslation("recovery-code-email.text", Platform.LOCALE, name, moment(usedAt),
                            device, unused));
        }
        catch (MailException ex) {
            LOG.warn("Recovery Code notification was not sent", ex);
        }
    }

    // UC-011 BR-007: "<browser> op <besturingssysteem>", with the names of the device table.
    String deviceDescription(String userAgent) {
        return translations.getTranslation("sign-in-email.device", Platform.LOCALE,
                DeviceDescription.browser(userAgent)
                        .orElseGet(() -> translations.getTranslation("sign-in-email.unknown-browser", Platform.LOCALE)),
                DeviceDescription.system(userAgent)
                        .orElseGet(() -> translations.getTranslation("sign-in-email.unknown-system", Platform.LOCALE)));
    }

    /**
     * UC-011 A7: the email of the block report to one Platform Host.
     * @throws MailException when the Email Service does not accept it
     */
    void sendBlockReport(String email, String text) {
        emailSender.send(email, translations.getTranslation("block-report.subject", Platform.LOCALE), text);
    }

    // UC-011 BR-008: The block report names the Staff User by name, never the email address.
    String blockReportText(String name, OffsetDateTime blockedAt) {
        return translations.getTranslation("block-report.text", Platform.LOCALE, name, moment(blockedAt));
    }

    // UC-011 BR-007: The moment as in the Invitation, to the second, in Europe/Brussels.
    private String moment(OffsetDateTime at) {
        return DateTimeFormatter.ofPattern(translations.getTranslation("invitation-email.moment", Platform.LOCALE), Platform.LOCALE)
                .format(at.atZoneSameInstant(Platform.ZONE));
    }
}
