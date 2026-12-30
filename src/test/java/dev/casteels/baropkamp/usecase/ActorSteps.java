package dev.casteels.baropkamp.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.browserless.SecuredBrowserlessApplicationContext;
import dev.casteels.baropkamp.account.PasswordRule;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.mockito.Mockito;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.security.core.Authentication;

/**
 * Steps every use case shares: who is signed in, the language the browser prefers (the screens stay
 * Dutch, C-012), the Email Service and the Leaked Password Service. Holds the browser window of the signed-in person for the other steps of a scenario.
 */
public class ActorSteps {

    private final SecuredBrowserlessApplicationContext<Authentication> app;
    private final JdbcClient jdbcClient;
    private final JavaMailSenderImpl mailSender;

    private final ListAppender<ILoggingEvent> applicationLog = new ListAppender<>();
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

    @Before
    public void watchApplicationLog() {
        applicationLog.start();
        passwordRuleLog().addAppender(applicationLog);
    }

    @After
    public void signOut() {
        if (window != null) {
            window.getUser().close();
        }
    }

    @After
    public void resetLeakedPasswordService() {
        CucumberSpringConfiguration.LEAKED_PASSWORD_SERVICE.reset();
        passwordRuleLog().detachAppender(applicationLog);
    }

    @Given("the password {string} is known from a data leak")
    public void passwordKnownFromDataLeak(String password) {
        CucumberSpringConfiguration.LEAKED_PASSWORD_SERVICE.leaked(password);
    }

    @Given("the Leaked Password Service does not answer within 2 seconds")
    public void leakedPasswordServiceDoesNotAnswer() {
        CucumberSpringConfiguration.LEAKED_PASSWORD_SERVICE.noAnswer();
    }

    @Then("the skipped check at the Leaked Password Service is written to the application log, without the password {string}")
    public void skippedCheckLogged(String password) {
        List<String> lines = applicationLog.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
        assertThat(lines).anySatisfy(line -> assertThat(line).contains("Leaked password check skipped"));
        assertThat(lines).noneSatisfy(line -> assertThat(line).contains(password));
    }

    private static Logger passwordRuleLog() {
        return (Logger) LoggerFactory.getLogger(PasswordRule.class);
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
        Mockito.doThrow(new MailSendException("refused")).when(mailSender).send(Mockito.any(MimeMessagePreparator.class));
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

    /** The emails handed to the Email Service, accepted or not: recipients, subject and the plain-text part. */
    public List<SimpleMailMessage> sentEmails() {
        return Mockito.mockingDetails(mailSender).getInvocations().stream()
                .filter(invocation -> invocation.getMethod().getName().equals("send"))
                .map(invocation -> invocation.getArgument(0))
                .filter(MimeMessagePreparator.class::isInstance)
                .map(preparator -> plainText((MimeMessagePreparator) preparator))
                .toList();
    }

    private static SimpleMailMessage plainText(MimeMessagePreparator preparator) {
        try {
            MimeMessage message = new MimeMessage((Session) null);
            preparator.prepare(message);
            SimpleMailMessage email = new SimpleMailMessage();
            email.setTo(Arrays.stream(message.getRecipients(Message.RecipientType.TO))
                    .map(address -> ((InternetAddress) address).getAddress()).toArray(String[]::new));
            email.setSubject(message.getSubject());
            email.setText((String) ((MimeMultipart) message.getContent()).getBodyPart(0).getContent());
            return email;
        }
        catch (Exception ex) {
            throw new IllegalStateException("The email could not be read", ex);
        }
    }
}
