package dev.casteels.baropkamp.email;

import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMultipart;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

/**
 * Hands an email to the Email Service, from the address of the platform: the plain text and the same text in the
 * shared {@link EmailLayout}, as multipart/alternative.
 */
@Component
public class EmailSender {

    private final JavaMailSender mailSender;
    private final String from;

    EmailSender(JavaMailSender mailSender, @Value("${baropkamp.mail.from}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    /** @throws MailException when the Email Service does not accept the email */
    public void send(String to, String subject, String text) {
        send(to, subject, text, null, null);
    }

    /**
     * The email with a button to the link it carries; the link stays in the text as well.
     * @throws MailException when the Email Service does not accept the email
     */
    public void send(String to, String subject, String text, String buttonLabel, String link) {
        mailSender.send(message -> {
            MimeMessageHelper helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            MimeBodyPart plain = new MimeBodyPart();
            plain.setText(text, StandardCharsets.UTF_8.name());
            MimeBodyPart html = new MimeBodyPart();
            html.setText(EmailLayout.html(subject, text, buttonLabel, link), StandardCharsets.UTF_8.name(), "html");
            message.setContent(new MimeMultipart("alternative", plain, html));
        });
    }
}
