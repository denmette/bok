package dev.casteels.baropkamp.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.browserless.SecuredBrowserlessApplicationContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import java.util.Locale;
import org.mockito.Mockito;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.core.Authentication;

/**
 * Steps every use case shares: who is signed in, the language the browser prefers (the screens stay
 * Dutch, C-012), and the Email
 * Service. Holds the browser window of the signed-in person for the other steps of a scenario.
 */
public class ActorSteps {

    private final SecuredBrowserlessApplicationContext<Authentication> app;
    private final JdbcClient jdbcClient;
    private final JavaMailSenderImpl mailSender;

    private BrowserlessUIContext window;
    private Locale locale = Locale.of("nl");

    public ActorSteps(SecuredBrowserlessApplicationContext<Authentication> app, JdbcClient jdbcClient,
            JavaMailSenderImpl mailSender) {
        this.app = app;
        this.jdbcClient = jdbcClient;
        this.mailSender = mailSender;
    }

    @Before
    public void resetEmailService() {
        Mockito.reset(mailSender);
    }

    @After
    public void signOut() {
        if (window != null) {
            window.getUser().close();
        }
    }

    @Given("the Platform Host {string} with email address {string} is signed in")
    public void platformHostIsSignedIn(String name, String email) {
        assertThat(jdbcClient.sql("select name from user_account where email = :email and platform_host")
                .param("email", email).query(String.class).optional()).contains(name);
        window = app.newUser(email, "PLATFORM_HOST").newWindow();
    }

    @Given("a member with email address {string} is signed in")
    public void memberIsSignedIn(String email) {
        window = app.newUser(email, "MEMBER").newWindow();
    }

    @Given("a Requester who is not signed in opens the public website")
    public void requesterOpensPublicWebsite() {
        window = app.newUser().newWindow();
    }

    @Given("the browser prefers English")
    public void browserPrefersEnglish() {
        locale = Locale.ENGLISH;
    }

    @Given("the Email Service does not accept emails")
    public void emailServiceDoesNotAcceptEmails() {
        Mockito.doThrow(new MailSendException("refused")).when(mailSender).send(Mockito.any(SimpleMailMessage.class));
    }

    /** The window of the signed-in person, showing the screens in the language the browser prefers. */
    public BrowserlessUIContext window() {
        assertThat(window).as("someone is signed in").isNotNull();
        window.activate();
        window.getUI().setLocale(locale);
        return window;
    }

    public JavaMailSenderImpl emailService() {
        return mailSender;
    }
}
