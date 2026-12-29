package dev.casteels.baropkamp.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMultipart;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessagePreparator;

/** Every email carries its plain text unchanged and the same text in the shared HTML layout. */
class EmailSenderTest {

    private static final String LINK = "https://example.test/invitation/abc?x=1&y=2";

    @Test
    void sendsThePlainTextAndTheEscapedHtmlAsAlternatives() throws Exception {
        String text = "Dag <Jan & \"Piet\">, kijk hier: " + LINK + "\n\nToelichting:\nregel 1\nregel 2";

        MimeMessage message = send(text, "Bevestig je aanvraag");

        assertThat(message.getSubject()).isEqualTo("Onderwerp <test>");
        MimeMultipart alternative = (MimeMultipart) message.getContent();
        assertThat(alternative.getContentType()).startsWith("multipart/alternative");
        assertThat(alternative.getCount()).isEqualTo(2);
        assertThat(alternative.getBodyPart(0).getContent()).isEqualTo(text);
        MimeMultipart related = (MimeMultipart) alternative.getBodyPart(1).getContent();
        assertThat(related.getContentType()).startsWith("multipart/related");
        assertThat(related.getBodyPart(1).getContentType()).startsWith("image/png");
        assertThat(((MimeBodyPart) related.getBodyPart(1)).getContentID()).isEqualTo("<logo>");
        String html = (String) related.getBodyPart(0).getContent();
        assertThat(html).contains("<html lang=\"nl\"", "<title>Onderwerp &lt;test&gt;</title>",
                "Dag &lt;Jan &amp; &quot;Piet&quot;&gt;", "Toelichting:<br>regel 1<br>regel 2",
                "href=\"https://example.test/invitation/abc?x=1&amp;y=2\"", ">Bevestig je aanvraag</a>",
                "<h1 style=\"margin:0 0 20px;font-size:22px;line-height:28px;font-weight:800;\">Onderwerp &lt;test&gt;</h1>",
                "src=\"cid:logo\"")
                .doesNotContain("<Jan", "src=\"http");
    }

    @Test
    void leavesTheButtonOutWithoutALink() throws Exception {
        MimeMultipart alternative = (MimeMultipart) send("Dag Jan.", null).getContent();

        String html = (String) ((MimeMultipart) alternative.getBodyPart(1).getContent()).getBodyPart(0).getContent();
        assertThat(html).contains("Dag Jan.").doesNotContain("<a ");
    }

    @Test
    void putsTheGreetingOnALineOfItsOwn() throws Exception {
        MimeMultipart alternative = (MimeMultipart) send("Dag Bo Baas, je account is aangemeld.", null).getContent();

        String html = (String) ((MimeMultipart) alternative.getBodyPart(1).getContent()).getBodyPart(0).getContent();
        assertThat(html).contains(">Dag Bo Baas,</p>", ">Je account is aangemeld.</p>");
        assertThat((String) alternative.getBodyPart(0).getContent()).isEqualTo("Dag Bo Baas, je account is aangemeld.");
    }

    private static MimeMessage send(String text, String buttonLabel) throws Exception {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        new EmailSender(mailSender, "no-reply@example.test")
                .send("someone@example.test", "Onderwerp <test>", text, buttonLabel, buttonLabel == null ? null : LINK);
        ArgumentCaptor<MimeMessagePreparator> sent = ArgumentCaptor.forClass(MimeMessagePreparator.class);
        verify(mailSender).send(sent.capture());
        MimeMessage message = new MimeMessage((Session) null);
        sent.getValue().prepare(message);
        message.saveChanges();
        return message;
    }
}
