package dev.casteels.baropkamp.account;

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
 * Sends Invitation emails through the Email Service, in Dutch and English (OQ-106).
 */
@Component
class InvitationMailer {

    private static final ZoneId PLATFORM_ZONE = ZoneId.of("Europe/Brussels");
    // UC-009 BR-003: The email states the exact expiry moment, never a date alone.
    private static final DateTimeFormatter DUTCH_EXPIRY = DateTimeFormatter
            .ofPattern("d MMMM yyyy 'om' HH:mm:ss '(Europe/Brussels)'", Locale.of("nl"));
    private static final DateTimeFormatter ENGLISH_EXPIRY = DateTimeFormatter
            .ofPattern("d MMMM yyyy 'at' HH:mm:ss '(Europe/Brussels)'", Locale.ENGLISH);

    private final JavaMailSender mailSender;
    private final String from;
    private final String baseUrl;

    InvitationMailer(JavaMailSender mailSender, @Value("${baropkamp.mail.from}") String from,
            @Value("${baropkamp.base-url}") String baseUrl) {
        this.mailSender = mailSender;
        this.from = from;
        this.baseUrl = baseUrl;
    }

    /**
     * UC-009 step 6: delivers the Invitation link to the invited person, with the moment its link
     * stops being valid (NFR-009).
     * @throws MailException when the Email Service does not accept the email (UC-009 A3)
     */
    // UC-009 BR-002: The Invitation gives its text in Dutch first, then English.
    void sendInvitation(String name, String email, String token, OffsetDateTime expiresAt) {
        String link = baseUrl + "/invitation/" + token;
        var expiry = expiresAt.atZoneSameInstant(PLATFORM_ZONE);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("Uitnodiging voor Bar op Kamp / Invitation to Bar op Kamp");
        message.setText("""
                Dag %1$s,

                Er is een gebruikersaccount voor je aangemaakt op Bar op Kamp. Vervolledig je \
                gebruikersaccount via deze link. De link kan één keer gebruikt worden en is geldig tot %3$s:
                %2$s

                ---

                Hello %1$s,

                A User Account was created for you on Bar op Kamp. Complete your User Account with \
                this link. The link can be used once and is valid until %4$s:
                %2$s
                """.formatted(name, link, DUTCH_EXPIRY.format(expiry), ENGLISH_EXPIRY.format(expiry)));
        mailSender.send(message);
    }
}
