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
 * Sends the emails of sign-in through the Email Service, in Dutch (C-012), with texts from the translation files.
 */
@Component
class SignInMailer {

    private static final ZoneId PLATFORM_ZONE = ZoneId.of("Europe/Brussels");
    private static final Locale DUTCH = Locale.of("nl");

    private final JavaMailSender mailSender;
    private final I18NProvider translations;
    private final String from;

    SignInMailer(JavaMailSender mailSender, I18NProvider translations, @Value("${baropkamp.mail.from}") String from) {
        this.mailSender = mailSender;
        this.translations = translations;
        this.from = from;
    }

    /**
     * UC-011 A5: the sign-in notification of a new device.
     * @throws MailException when the Email Service does not accept it (A10)
     */
    // UC-011 BR-007: Subject and text of the sign-in notification.
    void sendSignInNotification(String name, String email, OffsetDateTime signedInAt, String device) {
        send(email, translations.getTranslation("sign-in-email.subject", DUTCH),
                translations.getTranslation("sign-in-email.text", DUTCH, name, moment(signedInAt), device));
    }

    // UC-011 BR-007: "<browser> op <besturingssysteem>", with the names of the device table.
    String deviceDescription(String userAgent) {
        return translations.getTranslation("sign-in-email.device", DUTCH,
                DeviceDescription.browser(userAgent)
                        .orElseGet(() -> translations.getTranslation("sign-in-email.unknown-browser", DUTCH)),
                DeviceDescription.system(userAgent)
                        .orElseGet(() -> translations.getTranslation("sign-in-email.unknown-system", DUTCH)));
    }

    /**
     * UC-011 A7: the email of the block report to one Platform Host.
     * @throws MailException when the Email Service does not accept it
     */
    void sendBlockReport(String email, String text) {
        send(email, translations.getTranslation("block-report.subject", DUTCH), text);
    }

    // UC-011 BR-008: The block report names the Staff User by name, never the email address.
    String blockReportText(String name, OffsetDateTime blockedAt) {
        return translations.getTranslation("block-report.text", DUTCH, name, moment(blockedAt));
    }

    // UC-011 BR-007: The moment as in the Invitation, to the second, in Europe/Brussels.
    private String moment(OffsetDateTime at) {
        return DateTimeFormatter.ofPattern(translations.getTranslation("invitation-email.moment", DUTCH), DUTCH)
                .format(at.atZoneSameInstant(PLATFORM_ZONE));
    }

    private void send(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
}
