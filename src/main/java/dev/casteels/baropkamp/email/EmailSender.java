package dev.casteels.baropkamp.email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Component;

/**
 * Hands a plain-text email to the Email Service, from the address of the platform.
 */
@Component
public class EmailSender {

    private final MailSender mailSender;
    private final String from;

    EmailSender(MailSender mailSender, @Value("${baropkamp.mail.from}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    /** @throws MailException when the Email Service does not accept the email */
    public void send(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
}
