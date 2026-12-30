package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import dev.casteels.baropkamp.account.ui.CreateUserAccountView;
import dev.casteels.baropkamp.usecase.ActorSteps;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.MimeMessagePreparator;

/**
 * Steps of UC-009 Create User Account ({@code features/UC-009-create-user-account.feature}).
 */
public class CreateUserAccountSteps {

    private final ActorSteps actor;
    private final JdbcClient jdbcClient;

    private final Set<String> enteredEmails = new LinkedHashSet<>();
    private String lastEmail;

    public CreateUserAccountSteps(ActorSteps actor, JdbcClient jdbcClient) {
        this.actor = actor;
        this.jdbcClient = jdbcClient;
    }

    @After
    public void removeCreatedUserAccounts() {
        for (String email : enteredEmails) {
            String ofAccount = "user_account_id in (select id from user_account where lower(email) = lower(:email)"
                    + " and id < 900000)";
            jdbcClient.sql("delete from security_audit_log_entry where " + ofAccount).param("email", email).update();
            jdbcClient.sql("delete from invitation where " + ofAccount).param("email", email).update();
            jdbcClient.sql("delete from user_account where lower(email) = lower(:email) and id < 900000")
                    .param("email", email).update();
        }
    }

    @Given("a User Account of {string} with email address {string} exists in status {word}")
    public void userAccountExists(String name, String email, String status) {
        assertThat(jdbcClient.sql("select name || '|' || lower(status) from user_account where email = :email")
                .param("email", email).query(String.class).optional()).contains(name + "|" + status);
    }

    @When("the Platform Host opens Create User Account")
    public void platformHostOpensCreateUserAccount() {
        openCreateUserAccount();
    }

    @When("they open Create User Account")
    public void openCreateUserAccount() {
        actor.window().getUI().navigate("user-accounts/new");
    }

    @When("the Platform Host creates a User Account for {string} with email address {string}")
    public void createUserAccount(String name, String email) {
        BrowserlessUIContext window = actor.window();
        window.navigate(CreateUserAccountView.class);
        lastEmail = email;
        enteredEmails.add(email);
        window.test(window.find(TextField.class).single()).setValue(name);
        window.test(window.find(EmailField.class).single()).setValue(email);
        window.test(window.findInView(Button.class).single()).click();
    }

    @When("the Platform Host creates a User Account for {string} with an email address of {int} characters")
    public void createUserAccountWithEmailLength(String name, int length) {
        createUserAccount(name, emailAddressOfLength(length));
    }

    @When("the Platform Host creates a User Account with a name of {int} characters and email address {string}")
    public void createUserAccountWithNameLength(int length, String email) {
        createUserAccount("N".repeat(length), email);
    }

    @Then("Create User Account is shown")
    public void createUserAccountIsShown() {
        assertThat(actor.window().find(CreateUserAccountView.class).exists()).isTrue();
    }

    @Then("Create User Account is not shown")
    public void createUserAccountIsNotShown() {
        assertThat(actor.window().find(CreateUserAccountView.class).exists()).isFalse();
    }

    @Then("the confirmation {string} is shown")
    public void confirmationIsShown(String message) {
        BrowserlessUIContext window = actor.window();
        assertThat(window.test(window.find(Notification.class).single()).getText()).isEqualTo(message);
    }

    @Then("the confirmation {string} can be closed with a cross named {string}")
    public void confirmationHasCross(String message, String name) {
        BrowserlessUIContext window = actor.window();
        assertThat(window.find(Button.class, toast(message)).single().getAriaLabel()).contains(name);
    }

    @When("the Platform Host closes the confirmation with its cross")
    public void closeConfirmation() {
        BrowserlessUIContext window = actor.window();
        window.test(window.find(Button.class, window.find(Notification.class).single()).single()).click();
    }

    @Then("no confirmation is shown any more")
    public void noConfirmationShown() {
        assertThat(actor.window().find(Notification.class).all()).noneMatch(Notification::isOpened);
    }

    @Then("the confirmation {string} closes by itself after {int} seconds")
    public void confirmationClosesAfter(String message, int seconds) {
        assertThat(toast(message).getDuration()).isEqualTo(seconds * 1000);
    }

    @Then("the refusal {string} stays until it is closed and is announced at once")
    public void refusalStays(String message) {
        Notification toast = toast(message);
        // a duration of 0 keeps it open; an assertive one is read out at once
        assertThat(toast.getDuration()).isZero();
        assertThat(toast.isAssertive()).isTrue();
    }

    private Notification toast(String message) {
        BrowserlessUIContext window = actor.window();
        return window.find(Notification.class).all().stream()
                .filter(n -> window.test(n).getText().equals(message)).findFirst()
                .orElseThrow(() -> new AssertionError("No toast " + message));
    }

    @Then("the message {string} is shown")
    public void messageIsShown(String message) {
        // the result of the last action: a toast for a success, the message area of the screen otherwise
        var window = actor.window();
        assertThat(java.util.stream.Stream.concat(
                window.find(Notification.class).all().stream().map(n -> window.test(n).getText()),
                window.findInView(Paragraph.class).all().stream().filter(Paragraph::isVisible).map(Paragraph::getText))
                .filter(text -> !text.isEmpty())).contains(message);
    }

    @Then("the email address is refused with the message {string}")
    public void emailAddressIsRefused(String message) {
        assertRefused(actor.window().find(EmailField.class).single(), message);
    }

    @Then("the name is refused with the message {string}")
    public void nameIsRefused(String message) {
        assertRefused(actor.window().find(TextField.class).single(), message);
    }

    @Then("a User Account for {string} exists in status invited without the Platform Host role")
    public void userAccountIsInvited(String email) {
        assertThat(jdbcClient.sql("select status || '|' || platform_host from user_account where email = :email")
                .param("email", email).query(String.class).single()).isEqualTo("Invited|false");
    }

    @Then("a User Account for that email address exists in status invited")
    public void lastUserAccountIsInvited() {
        assertThat(jdbcClient.sql("select status from user_account where email = :email")
                .param("email", lastEmail).query(String.class).single()).isEqualTo("Invited");
    }

    @Then("no User Account is created for that email address")
    public void noUserAccountIsCreated() {
        assertThat(countUserAccounts(lastEmail)).isZero();
    }

    @Then("there is exactly one User Account for {string}")
    public void exactlyOneUserAccount(String email) {
        assertThat(countUserAccounts(email)).isEqualTo(1);
    }

    @Then("the User Account of {string} has one Invitation that is not used")
    public void oneOpenInvitation(String email) {
        assertThat(jdbcClient.sql("""
                select count(*) from invitation i join user_account u on u.id = i.user_account_id
                where u.email = :email and i.used_at is null and i.invalidated_at is null""")
                .param("email", email).query(Integer.class).single()).isEqualTo(1);
    }

    @Then("the Security Audit Log records that {string} created the User Account of {string}")
    public void auditLogRecordsCreation(String platformHostEmail, String email) {
        // NFR-021: with the Staff User and the time, which is the moment of the creation
        assertThat(jdbcClient.sql("""
                select actor.email from security_audit_log_entry a
                join user_account u on u.id = a.user_account_id
                join user_account actor on actor.id = a.actor_id
                where u.email = :email and a.event_type = 'Account Created'
                  and a.occurred_at between :from and :to""")
                // the JVM's clock, not the database's: the two may differ on a container host
                .param("email", email).param("from", OffsetDateTime.now().minusMinutes(1))
                .param("to", OffsetDateTime.now()).query(String.class).single()).isEqualTo(platformHostEmail);
    }

    @Then("an Invitation email is sent to {string}")
    public void invitationEmailIsSent(String email) {
        assertThat(sentEmail().getTo()).containsExactly(email);
    }

    @Then("the Invitation expires exactly {int} days after it was handed to the Email Service")
    public void invitationIsValidFor(int days) {
        // BR-003, BR-004: the expiry moment is 14 days after the one hand-over moment, in whole seconds
        var handoverAt = invitationTime("handover_at");
        assertThat(handoverAt.getNano()).isZero();
        assertThat(invitationTime("expires_at")).isEqualTo(handoverAt.plusDays(days));
    }

    // BR-002: in Dutch; BR-003: date, time to the second and time zone Europe/Brussels
    @Then("the Invitation email states that moment as {string}")
    public void invitationStatesExpiry(String format) {
        assertThat(format).isEqualTo("<dag> <maand> <jaar> om <uu:mm:ss> (Europe/Brussels)");
        var expiry = invitationTime("expires_at").atZoneSameInstant(ZoneId.of("Europe/Brussels"));
        String moment = DateTimeFormatter.ofPattern("d MMMM yyyy 'om' HH:mm:ss '(Europe/Brussels)'", Locale.of("nl"))
                .format(expiry);
        assertThat(sentEmail().getText()).contains("geldig tot " + moment);
    }

    // BR-002: the subject of the Invitation
    @Then("the Invitation email has the subject {string}")
    public void invitationHasSubject(String subject) {
        assertThat(sentEmail().getSubject()).isEqualTo(subject);
    }

    // BR-002: the exact text, with the expiry moment of BR-003 and a one-time link
    @Then("the Invitation email reads {string}")
    public void invitationReads(String text) {
        var expiry = invitationTime("expires_at").atZoneSameInstant(ZoneId.of("Europe/Brussels"));
        String moment = DateTimeFormatter.ofPattern("d MMMM yyyy 'om' HH:mm:ss '(Europe/Brussels)'", Locale.of("nl"))
                .format(expiry);
        String[] parts = text.replace("<moment>", moment).split("<link>", -1);
        String body = sentEmail().getText();
        assertThat(body).startsWith(parts[0]).endsWith(parts[1]);
        assertThat(body.substring(parts[0].length(), body.length() - parts[1].length())).matches("https?://\\S+/invitation/\\S+");
    }

    @Then("no Invitation is recorded for {string}")
    public void noInvitationIsRecorded(String email) {
        assertThat(jdbcClient.sql("""
                select count(*) from invitation i join user_account u on u.id = i.user_account_id
                where u.email = :email""").param("email", email).query(Integer.class).single()).isZero();
    }

    @Then("no Invitation email is sent")
    public void noInvitationEmailIsSent() {
        verify(actor.emailService(), never()).send(any(MimeMessagePreparator.class));
    }

    private SimpleMailMessage sentEmail() {
        assertThat(actor.sentEmails()).hasSize(1);
        return actor.sentEmails().getFirst();
    }

    private OffsetDateTime invitationTime(String column) {
        return jdbcClient.sql("select i." + column
                + " from invitation i join user_account u on u.id = i.user_account_id where u.email = :email")
                .param("email", lastEmail).query(OffsetDateTime.class).single();
    }

    private int countUserAccounts(String email) {
        return jdbcClient.sql("select count(*) from user_account where lower(email) = lower(:email)")
                .param("email", email).query(Integer.class).single();
    }

    private static void assertRefused(HasValidation field, String message) {
        assertThat(field.isInvalid()).isTrue();
        assertThat(field.getErrorMessage()).isEqualTo(message);
    }

    /** A valid email address of exactly the given length, with labels of at most 61 characters. */
    private static String emailAddressOfLength(int length) {
        String prefix = "nora@";
        String suffix = ".example.test";
        int labelsLength = length - prefix.length() - suffix.length();
        StringBuilder labels = new StringBuilder();
        while (labels.length() < labelsLength) {
            int room = labelsLength - labels.length();
            if (!labels.isEmpty()) {
                if (room < 2) {
                    labels.append('x');
                    continue;
                }
                labels.append('.');
                room--;
            }
            labels.append("x".repeat(Math.min(room, 60)));
        }
        return prefix + labels + suffix;
    }
}
