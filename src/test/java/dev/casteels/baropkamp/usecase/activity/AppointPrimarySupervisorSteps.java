package dev.casteels.baropkamp.usecase.activity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.RouterLink;
import dev.casteels.baropkamp.account.UserAccountStatus;
import dev.casteels.baropkamp.account.UserAccountSummary;
import dev.casteels.baropkamp.activity.ActivityOption;
import dev.casteels.baropkamp.activity.ui.AppointPrimarySupervisorView;
import dev.casteels.baropkamp.usecase.ActorSteps;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.sql.DataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.MimeMessagePreparator;

/**
 * Steps of UC-004 Appoint Primary Supervisor: they drive the screen of the Platform Host and read back the roles,
 * Pending Assignments, Invitations, notifications and Security Audit Log entries. After every scenario the UC-004
 * test data is deleted and loaded again.
 */
public class AppointPrimarySupervisorSteps {

    private static final String ACTIVITIES = "(900501, 900502, 900503, 900504, 900505, 900506, 900507)";
    private static final String ACCOUNTS = "(select id from user_account where email like '%@uc004.example.test')";

    private final ActorSteps actor;
    private final JdbcClient jdbcClient;
    private final DataSource dataSource;

    public AppointPrimarySupervisorSteps(ActorSteps actor, JdbcClient jdbcClient, DataSource dataSource) {
        this.actor = actor;
        this.jdbcClient = jdbcClient;
        this.dataSource = dataSource;
    }

    @After("@UC-004")
    public void restoreTestData() {
        jdbcClient.sql("delete from notification where activity_id in " + ACTIVITIES + " or recipient_id in "
                + ACCOUNTS + " or notification_type = 'Assignment To Disabled Account'").update();
        jdbcClient.sql("delete from security_audit_log_entry where activity_id in " + ACTIVITIES
                + " or user_account_id in " + ACCOUNTS).update();
        jdbcClient.sql("delete from invitation where user_account_id in " + ACCOUNTS).update();
        jdbcClient.sql("delete from pending_assignment where activity_id in " + ACTIVITIES).update();
        jdbcClient.sql("delete from activity_role where activity_id in " + ACTIVITIES).update();
        jdbcClient.sql("delete from user_account where email like '%@uc004.example.test'").update();
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/R__uc004_appoint_primary_supervisor.sql"))
                .execute(dataSource);
    }

    @Given("the Platform Host opens {string}")
    public void opens(String item) {
        window().getUI().navigate("app");
        RouterLink link = window().find(RouterLink.class).withText(item).all().getFirst();
        window().getUI().navigate(link.getHref());
        assertThat(window().find(AppointPrimarySupervisorView.class).exists()).isTrue();
    }

    @When("the Platform Host chooses the Activity {string}")
    public void choosesActivity(String name) {
        window().test(activity()).selectItem(name);
    }

    @When("the Platform Host searches for {string}")
    public void searches(String term) {
        if (!onStep("account-search")) {
            next();
        }
        window().test(window().find(TextField.class).id("account-search")).setValue(term);
    }

    @When("the Platform Host confirms the appointment")
    public void confirmsAppointment() {
        next();
        choosesButton("Aanstellen");
    }

    @When("the Platform Host chooses {string} from the search results")
    public void choosesResult(String name) {
        Grid<UserAccountSummary> grid = results();
        var tester = window().test(grid);
        for (int row = 0; row < tester.size(); row++) {
            if (tester.getCellText(row, 0).equals(name)) {
                tester.select(row);
                return;
            }
        }
        throw new AssertionError("No search result " + name);
    }

    @When("the Platform Host chooses {string}")
    public void choosesButton(String text) {
        window().test(window().find(Button.class).withText(text).single()).click();
    }

    @When("the Platform Host appoints {string} with email address {string} for {string}")
    public void appoints(String name, String email, String activityName) {
        appoint(name, email, activityName, null);
    }

    @When("the Platform Host appoints {string} with email address {string} for {string}, the current one keeping {string}")
    public void appointsReplacing(String name, String email, String activityName, String access) {
        appoint(name, email, activityName, access);
    }

    @When("the Platform Host appoints a person with a name of {int} characters and email address {string} for {string}")
    public void appointsNameOfLength(int length, String email, String activityName) {
        appoint("N".repeat(length), email, activityName, null);
    }

    /** Goes through the steps of the screen; stops at a step that marks what is missing or refused. */
    private void appoint(String name, String email, String activityName, String access) {
        // a second appointment in the same visit starts over at the first step
        while (!onStep("appoint-activity")) {
            choosesButton("Terug");
        }
        choosesActivity(activityName);
        if (access != null) {
            window().test(formerAccess()).selectItem(access);
        }
        next();
        if (!onStep("appoint-name")) {
            return;
        }
        window().test(window().find(TextField.class).id("appoint-name")).setValue(name);
        window().test(window().find(EmailField.class).id("appoint-email")).setValue(email);
        next();
        if (onStep("appoint")) {
            choosesButton("Aanstellen");
        }
    }

    private void next() {
        choosesButton("Volgende");
    }

    /** Whether the step of the screen that holds the component with this id is shown. */
    private boolean onStep(String id) {
        return window().find(com.vaadin.flow.component.Component.class).withId(id).exists();
    }

    @Then("the Activities offered include {string}, {string} and {string}")
    public void activitiesInclude(String first, String second, String third) {
        assertThat(offered()).contains(first, second, third);
    }

    @Then("the Activities offered include {string} and {string}")
    public void activitiesIncludeTwo(String first, String second) {
        assertThat(offered()).contains(first, second);
    }

    @Then("the Activities offered do not include {string}")
    public void activitiesDoNotInclude(String name) {
        assertThat(offered()).doesNotContain(name);
    }

    @Then("{string} holds {string} and {string} holds {string}")
    public void fieldsHold(String nameLabel, String name, String emailLabel, String email) {
        TextField nameField = window().find(TextField.class).id("appoint-name");
        EmailField emailField = window().find(EmailField.class).id("appoint-email");
        assertThat(nameField.getLabel()).isEqualTo(nameLabel);
        assertThat(nameField.getValue()).isEqualTo(name);
        assertThat(emailField.getLabel()).isEqualTo(emailLabel);
        assertThat(emailField.getValue()).isEqualTo(email);
    }

    @Then("the screen states {string}")
    public void screenStates(String text) {
        // the outcome of the appointment is a toast
        assertThat(window().find(com.vaadin.flow.component.notification.Notification.class).all().stream()
                .map(n -> window().test(n).getText())).contains(text);
    }

    @Then("the screen shows {string}")
    public void screenShows(String text) {
        Paragraph current = window().find(Paragraph.class).id("current-primary");
        assertThat(current.isVisible()).isTrue();
        assertThat(current.getText()).isEqualTo(text);
    }

    @Then("the screen asks {string} with {string} and {string}, none chosen")
    public void screenAsks(String question, String member, String none) {
        RadioButtonGroup<Boolean> group = formerAccess();
        assertThat(group.isVisible()).isTrue();
        assertThat(group.getLabel()).isEqualTo(question);
        assertThat(List.of(group.getItemLabelGenerator().apply(true), group.getItemLabelGenerator().apply(false)))
                .containsExactly(member, none);
        assertThat(group.getValue()).isNull();
    }

    @Then("the choice of the remaining access is marked with {string}")
    public void choiceMarked(String message) {
        assertThat(formerAccess().isInvalid()).isTrue();
        assertThat(formerAccess().getErrorMessage()).isEqualTo(message);
    }

    @Then("the email address is marked with {string}")
    public void emailMarked(String message) {
        EmailField email = window().find(EmailField.class).id("appoint-email");
        assertThat(email.isInvalid()).isTrue();
        assertThat(email.getErrorMessage()).isEqualTo(message);
    }

    @Then("the name of the person is marked with {string}")
    public void nameMarked(String message) {
        TextField name = window().find(TextField.class).id("appoint-name");
        assertThat(name.isInvalid()).isTrue();
        assertThat(name.getErrorMessage()).isEqualTo(message);
    }

    @Then("a User Account with a name of {int} characters and email address {string} exists")
    public void userAccountWithNameLength(int length, String email) {
        assertThat(jdbcClient.sql("select name from user_account where email = :email")
                .param("email", email).query(String.class).list()).containsExactly("N".repeat(length));
    }

    @Then("the search results include:")
    public void searchResultsInclude(DataTable expected) {
        var tester = window().test(results());
        List<List<String>> rows = new java.util.ArrayList<>();
        for (int row = 0; row < tester.size(); row++) {
            rows.add(List.of(tester.getCellText(row, 0), tester.getCellText(row, 1), tester.getCellText(row, 2)));
        }
        for (Map<String, String> row : expected.asMaps()) {
            assertThat(rows).contains(List.of(row.get("Naam"), row.get("E-mailadres"), row.get("Status")));
        }
    }

    @Then("the search results include no deleted User Account")
    public void noDeletedResult() {
        var tester = window().test(results());
        assertThat(tester.size()).isPositive();
        for (int row = 0; row < tester.size(); row++) {
            assertThat(tester.getRow(row).status()).isNotEqualTo(UserAccountStatus.DELETED);
        }
    }

    @Then("exactly one User Account has the email address {string}")
    public void oneUserAccount(String email) {
        assertThat(jdbcClient.sql("select count(*) from user_account where lower(email) = lower(:email)")
                .param("email", email).query(Integer.class).single()).isEqualTo(1);
    }

    @Then("the Invitation {string} is not valid")
    public void invitationNotValid(String tokenHash) {
        assertThat(jdbcClient.sql("""
                select used_at is not null or invalidated_at is not null or expires_at < now()
                from invitation where token_hash = :hash
                """).param("hash", tokenHash).query(Boolean.class).single()).isTrue();
    }

    @Then("{string} is the Primary Supervisor of {string}")
    public void isPrimarySupervisor(String name, String activityName) {
        assertThat(jdbcClient.sql("""
                select u.name from activity_role r join user_account u on u.id = r.user_account_id
                join activity a on a.id = r.activity_id where a.name = :activity and r.role = 'Primary Supervisor'
                """).param("activity", activityName).query(String.class).list()).containsExactly(name);
    }

    @Then("{string} has no Primary Supervisor")
    public void hasNoPrimarySupervisor(String activityName) {
        assertThat(jdbcClient.sql("""
                select count(*) from activity_role r join activity a on a.id = r.activity_id
                where a.name = :activity and r.role = 'Primary Supervisor'
                """).param("activity", activityName).query(Integer.class).single()).isZero();
    }

    @Then("{string} is available to {string}")
    public void isAvailable(String activityName, String name) {
        assertThat(roles(name, activityName)).isNotEmpty();
    }

    @Then("{string} is a {string} of {string}")
    public void hasRole(String name, String role, String activityName) {
        assertThat(roles(name, activityName)).containsExactly(role);
    }

    @Then("{string} has no role in {string}")
    public void hasNoRole(String name, String activityName) {
        assertThat(roles(name, activityName)).isEmpty();
    }

    @Then("{string} has exactly one role in {string}")
    public void hasOneRole(String name, String activityName) {
        assertThat(roles(name, activityName)).containsExactly("Primary Supervisor");
    }

    @Then("{string} has one Pending Assignment as {string} in {string}")
    public void hasPending(String email, String role, String activityName) {
        assertThat(pendingRoles(email, activityName)).containsExactly(role);
    }

    @Then("{string} has one Pending Assignment as {string} in {string} in which the current one stays a Member")
    public void hasPendingKeepingMember(String email, String role, String activityName) {
        hasPending(email, role, activityName);
        assertThat(jdbcClient.sql("""
                select p.former_primary_keeps_member from pending_assignment p join activity a on a.id = p.activity_id
                where a.name = :activity and lower(p.email) = lower(:email)
                """).param("activity", activityName).param("email", email).query(Boolean.class).single()).isTrue();
    }

    @Then("{string} has no Pending Assignment in {string}")
    public void hasNoPending(String email, String activityName) {
        assertThat(pendingRoles(email, activityName)).isEmpty();
    }

    @Then("a User Account {string} with email address {string} exists in status {string}")
    public void userAccountExists(String name, String email, String status) {
        assertThat(jdbcClient.sql("select name || '|' || status from user_account where email = :email")
                .param("email", email).query(String.class).list()).containsExactly(name + "|" + status);
    }

    @Then("no User Account with email address {string} exists")
    public void noUserAccount(String email) {
        assertThat(jdbcClient.sql("select count(*) from user_account where lower(email) = lower(:email)")
                .param("email", email).query(Integer.class).single()).isZero();
    }

    @Then("the Security Audit Log records a {string} to {string} of {string} in {string} by {string}")
    public void auditRoleChange(String type, String role, String name, String activityName, String actor) {
        assertThat(audit(type, name, activityName, actor)).contains(role);
    }

    @Then("the Security Audit Log records {string} of {string} in {string} by {string}")
    public void auditEvent(String type, String name, String activityName, String actor) {
        assertThat(audit(type, name, activityName, actor)).isNotEmpty();
    }

    @Then("the Security Audit Log records {string} and {string} for {string} by {string}")
    public void auditTwo(String first, String second, String name, String actor) {
        List<String> types = jdbcClient.sql("""
                select e.event_type from security_audit_log_entry e join user_account u on u.id = e.user_account_id
                join user_account a on a.id = e.actor_id where u.name = :name and a.name = :actor
                """).param("name", name).param("actor", actor).query(String.class).list();
        assertThat(types).contains(first, second);
    }

    @Then("the Notification Centre of {string} holds {string}")
    public void notificationHolds(String name, String message) {
        assertThat(jdbcClient.sql("""
                select n.message from notification n join user_account u on u.id = n.recipient_id
                where u.name = :name and n.hidden_at is null
                """).param("name", name).query(String.class).list()).contains(message);
    }

    @Then("the notification {string} of {string} is hidden")
    public void notificationHidden(String message, String name) {
        assertThat(jdbcClient.sql("""
                select n.hidden_at is not null from notification n join user_account u on u.id = n.recipient_id
                where u.name = :name and n.message = :message
                """).param("name", name).param("message", message).query(Boolean.class).single()).isTrue();
    }

    @Then("the notification {string} is closed as {string}")
    public void notificationClosed(String message, String outcome) {
        assertThat(jdbcClient.sql("select outcome from notification where message = :message")
                .param("message", message).query(String.class).single()).isEqualTo(outcome);
    }

    @Then("every active Platform Host has the action-required Platform-Level Notification {string}")
    public void platformHostsNotified(String message) {
        assertThat(jdbcClient.sql("""
                select count(*) from user_account u where u.platform_host and u.status = 'Active'
                and not exists (select 1 from notification n where n.recipient_id = u.id and n.platform_level
                                and n.action_required and n.message = :message)
                """).param("message", message).query(Integer.class).single()).isZero();
    }

    @Then("{string} has one valid Invitation")
    public void oneValidInvitation(String name) {
        assertThat(invitations(name, "used_at is null and invalidated_at is null")).isEqualTo(1);
    }

    @Then("{string} has no Invitation")
    public void noInvitation(String name) {
        assertThat(invitations(name, "true")).isZero();
    }

    @Then("the new Invitation of {string} expires {int} days after it was handed over")
    public void newInvitationExpires(String name, int days) {
        assertThat(jdbcClient.sql("""
                select i.expires_at - i.handover_at = make_interval(days => :days) from invitation i
                join user_account u on u.id = i.user_account_id
                where u.name = :name and i.used_at is null and i.invalidated_at is null
                """).param("name", name).param("days", days).query(Boolean.class).single()).isTrue();
    }

    @Then("no new Invitation is recorded for {string}")
    public void noNewInvitation(String name) {
        assertThat(invitations(name, "i.token_hash not like 'uc004-%'")).isZero();
    }

    @Then("the earlier Invitation {string} is still valid")
    public void earlierStillValid(String tokenHash) {
        assertThat(jdbcClient.sql("""
                select used_at is null and invalidated_at is null and expires_at > now()
                from invitation where token_hash = :hash
                """).param("hash", tokenHash).query(Boolean.class).single()).isTrue();
    }

    @Then("the earlier Invitation {string} is no longer valid")
    public void earlierInvalid(String tokenHash) {
        assertThat(jdbcClient.sql("select invalidated_at is not null from invitation where token_hash = :hash")
                .param("hash", tokenHash).query(Boolean.class).single()).isTrue();
    }

    @Then("the Email Service delivered to {string} the email {string}:")
    public void emailDelivered(String to, String subject, String text) {
        SimpleMailMessage email = emailTo(to);
        assertThat(email.getSubject()).isEqualTo(subject);
        assertThat(email.getText()).isEqualTo(text);
    }

    // BR-008: the Invitation text of UC-009 BR-002, with the expiry moment of UC-009 BR-003 and a one-time link
    @Then("the Email Service delivered to {string} an email {string} that reads {string}")
    public void invitationEmailReads(String to, String subject, String text) {
        OffsetDateTime expiresAt = jdbcClient.sql("""
                select i.expires_at from invitation i join user_account u on u.id = i.user_account_id
                where u.email = :email and i.used_at is null and i.invalidated_at is null
                """).param("email", to).query(OffsetDateTime.class).single();
        String moment = DateTimeFormatter.ofPattern("d MMMM yyyy 'om' HH:mm:ss '(Europe/Brussels)'", Locale.of("nl"))
                .format(expiresAt.atZoneSameInstant(ZoneId.of("Europe/Brussels")));
        String[] parts = text.replace("<moment>", moment).split("<link>", -1);
        SimpleMailMessage email = emailTo(to);
        assertThat(email.getSubject()).isEqualTo(subject);
        String body = email.getText();
        assertThat(body).startsWith(parts[0]).endsWith(parts[1]);
        assertThat(body.substring(parts[0].length(), body.length() - parts[1].length()))
                .matches("https?://\\S+/invitation/\\S+");
    }

    @Then("the Email Service delivered no email to {string}")
    public void noEmail(String to) {
        assertThat(sentEmails()).noneMatch(email -> List.of(Objects.requireNonNull(email.getTo())).contains(to));
    }

    private SimpleMailMessage emailTo(String to) {
        verify(actor.emailService(), atLeast(1)).send(any(MimeMessagePreparator.class));
        return sentEmails().stream().filter(email -> List.of(Objects.requireNonNull(email.getTo())).contains(to))
                .reduce((first, second) -> second).orElseThrow(() -> new AssertionError("No email to " + to));
    }

    private List<SimpleMailMessage> sentEmails() {
        return actor.sentEmails();
    }

    private List<String> roles(String name, String activityName) {
        return jdbcClient.sql("""
                select r.role from activity_role r join user_account u on u.id = r.user_account_id
                join activity a on a.id = r.activity_id where u.name = :name and a.name = :activity
                """).param("name", name).param("activity", activityName).query(String.class).list();
    }

    private List<String> pendingRoles(String email, String activityName) {
        return jdbcClient.sql("""
                select p.role from pending_assignment p join activity a on a.id = p.activity_id
                where a.name = :activity and lower(p.email) = lower(:email)
                """).param("activity", activityName).param("email", email).query(String.class).list();
    }

    private List<String> audit(String type, String name, String activityName, String actorName) {
        return jdbcClient.sql("""
                select coalesce(e.details, '') from security_audit_log_entry e
                join user_account u on u.id = e.user_account_id join user_account a on a.id = e.actor_id
                join activity act on act.id = e.activity_id
                where e.event_type = :type and u.name = :name and act.name = :activity and a.name = :actor
                """).param("type", type).param("name", name).param("activity", activityName)
                .param("actor", actorName).query(String.class).list();
    }

    private int invitations(String name, String condition) {
        return jdbcClient.sql("select count(*) from invitation i join user_account u on u.id = i.user_account_id "
                + "where u.name = :name and " + condition).param("name", name).query(Integer.class).single();
    }

    private List<String> offered() {
        return activity().getListDataView().getItems().map(ActivityOption::name).toList();
    }

    @SuppressWarnings("unchecked")
    @When("the Platform Host chooses to appoint the Primary Supervisor of the new Activity")
    public void choosesToAppointNewActivity() {
        window().test(window().find(Button.class).id("appoint-new-activity")).click();
    }

    @Then("the appointment of the Primary Supervisor opens with the Activity {string} chosen")
    public void appointmentOpensWith(String activityName) {
        assertThat(window().find(AppointPrimarySupervisorView.class).exists()).isTrue();
        assertThat(activity().getValue().name()).isEqualTo(activityName);
    }

    private ComboBox<ActivityOption> activity() {
        return window().find(ComboBox.class).id("appoint-activity");
    }

    @SuppressWarnings("unchecked")
    private RadioButtonGroup<Boolean> formerAccess() {
        return window().find(RadioButtonGroup.class).id("former-access");
    }

    @SuppressWarnings("unchecked")
    private Grid<UserAccountSummary> results() {
        return window().find(Grid.class).id("account-results");
    }

    private BrowserlessUIContext window() {
        return actor.window();
    }
}
