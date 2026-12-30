package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.RouterLink;
import dev.casteels.baropkamp.account.UserAccountSummary;
import dev.casteels.baropkamp.account.ui.CreateUserAccountView;
import dev.casteels.baropkamp.account.ui.GrantPlatformHostRoleView;
import dev.casteels.baropkamp.usecase.ActorSteps;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.SimpleMailMessage;

/**
 * Steps of UC-049 Grant Platform Host Role ({@code features/UC-049-grant-platform-host-role.feature}), and the
 * grant that UC-011 BR-001 starts from.
 */
public class GrantPlatformHostRoleSteps {

    // the User Accounts of R__uc049_grant_platform_host_role.sql that the scenarios grant the role
    private static final List<Long> GRANTED = List.of(900170L, 900171L);

    private final ActorSteps actor;
    private final SignInSteps signIn;
    private final JdbcClient jdbcClient;
    private final Environment environment;

    private OffsetDateTime scenarioStart;

    public GrantPlatformHostRoleSteps(ActorSteps actor, SignInSteps signIn, JdbcClient jdbcClient,
            Environment environment) {
        this.actor = actor;
        this.signIn = signIn;
        this.jdbcClient = jdbcClient;
        this.environment = environment;
    }

    @Before
    public void startScenario() {
        scenarioStart = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).minusSeconds(1);
    }

    @After
    public void takeTheRoleAwayAgain() {
        jdbcClient.sql("delete from notification where recipient_id in (:ids)").param("ids", GRANTED).update();
        jdbcClient.sql("delete from security_audit_log_entry where user_account_id in (:ids) and event_type = 'Role Change'")
                .param("ids", GRANTED).update();
        jdbcClient.sql("""
                update user_account set platform_host = false, status = case id when 900170 then 'Active' else 'Invited' end,
                    disabled_reason = null, disabled_at = null
                where id in (:ids)""").param("ids", GRANTED).update();
    }

    // --- preconditions ---

    @Given("an open Platform-Level Notification and a handled one exist")
    public void openAndHandledNotificationExist() {
        assertThat(jdbcClient.sql("""
                select (handled_at is null)::text from notification where id in (900570, 900571) and platform_level
                order by id""").query(String.class).list()).containsExactly("true", "false");
    }

    @Given("the Platform Host role is granted to {string} meanwhile")
    public void roleGrantedMeanwhile(String email) {
        // a competing change: the grant of UC-049 while the session runs
        jdbcClient.sql("update user_account set platform_host = true where email = :email").param("email", email)
                .update();
    }

    // --- the Platform Host ---

    @When("the Platform Host opens Grant Platform Host Role")
    public void platformHostOpens() {
        openGrantPlatformHostRole();
    }

    @When("they open Grant Platform Host Role")
    public void openGrantPlatformHostRole() {
        actor.window().getUI().navigate("platform-hosts/new");
    }

    @When("the Platform Host chooses to grant the Platform Host role to {string}")
    public void choosesToGrant(String email) {
        BrowserlessUIContext window = actor.window();
        window.navigate(GrantPlatformHostRoleView.class);
        window.test(window.find(TextField.class).id("platform-host-search")).setValue(email);
        Grid<UserAccountSummary> grid = window.find(Grid.class).id("platform-host-results");
        var results = window.test(grid);
        for (int row = 0; row < results.size(); row++) {
            if (results.getCellText(row, 1).equals(email)) {
                results.select(row);
                window.test(window.find(Button.class).id("grant-platform-host")).click();
                return;
            }
        }
        throw new AssertionError("No search result " + email);
    }

    @When("the Platform Host confirms")
    public void confirms() {
        BrowserlessUIContext window = actor.window();
        window.test(confirmation(window)).confirm();
    }

    @When("the Platform Host does not confirm")
    public void doesNotConfirm() {
        BrowserlessUIContext window = actor.window();
        window.test(confirmation(window)).cancel();
    }

    @When("the Platform Host grants the Platform Host role to {string}")
    public void grants(String email) {
        choosesToGrant(email);
        confirms();
    }

    @When("the User Account of {string} is disabled meanwhile")
    public void disabledMeanwhile(String email) {
        // a competing change: UC-013 disables the User Account while the confirmation is asked for
        jdbcClient.sql("""
                update user_account set status = 'Disabled', disabled_reason = 'Test data: disabled meanwhile',
                    disabled_at = now()
                where email = :email""").param("email", email).update();
    }

    @Then("the confirmation {string} is asked for")
    public void confirmationAskedFor(String text) {
        BrowserlessUIContext window = actor.window();
        assertThat(window.test(confirmation(window)).getText()).isEqualTo(text);
    }

    @Then("no confirmation is asked for")
    public void noConfirmation() {
        assertThat(actor.window().find(ConfirmDialog.class).all().stream().filter(ConfirmDialog::isOpened))
                .isEmpty();
    }

    @Then("Grant Platform Host Role is shown")
    public void viewShown() {
        assertThat(actor.window().find(GrantPlatformHostRoleView.class).exists()).isTrue();
    }

    @Then("Grant Platform Host Role is not shown")
    public void viewNotShown() {
        assertThat(actor.window().find(GrantPlatformHostRoleView.class).exists()).isFalse();
    }

    // --- the new Platform Host ---

    @When("{string} signs in again")
    public void signsInAgain(String email) {
        signIn.signInAs(email);
    }

    @Then("the session of {string} that started before the grant does not reach the platform functions")
    public void earlierSessionHasNoAccess(String email) {
        BrowserlessUIContext window = signIn.window();
        window.getUI().navigate("user-accounts/new");
        assertThat(window.find(CreateUserAccountView.class).exists()).isFalse();
        window.getUI().navigate("platform-hosts/new");
        assertThat(window.find(GrantPlatformHostRoleView.class).exists()).isFalse();
        assertThat(window.find(RouterLink.class).withText("Account aanmaken").exists()).isFalse();
    }

    // --- outcomes in the data ---

    @Then("{string} has the Platform Host role")
    public void hasRole(String email) {
        assertThat(platformHost(email)).isTrue();
    }

    @Then("{string} does not have the Platform Host role")
    public void hasNoRole(String email) {
        assertThat(platformHost(email)).isFalse();
    }

    @Then("the Security Audit Log records the Role Change of {string} to Platform Host by {string}")
    public void roleChangeRecorded(String email, String platformHostEmail) {
        assertThat(roleChanges(email)).containsExactly(platformHostEmail);
    }

    @Then("the Security Audit Log records the Role Change of {string} to Platform Host")
    public void roleChangeRecorded(String email) {
        assertThat(roleChanges(email)).hasSize(1);
    }

    @Then("no Role Change is recorded for {string}")
    public void noRoleChange(String email) {
        assertThat(roleChanges(email)).isEmpty();
    }

    @Then("{string} has a copy of every open Platform-Level Notification")
    public void hasEveryOpenNotification(String email) {
        List<Long> open = jdbcClient.sql("""
                select distinct n.notification_group from notification n join user_account u on u.id = n.recipient_id
                where n.platform_level and n.handled_at is null and n.hidden_at is null and u.email <> :email""")
                .param("email", email).query(Long.class).list();
        assertThat(open).contains(900570L);
        assertThat(groupsOf(email)).containsExactlyInAnyOrderElementsOf(open);
    }

    @Then("{string} has no copy of a handled Platform-Level Notification")
    public void hasNoHandledNotification(String email) {
        assertThat(groupsOf(email)).doesNotContain(900571L);
    }

    @Then("{string} has no Platform-Level Notification")
    public void hasNoNotification(String email) {
        assertThat(groupsOf(email)).isEmpty();
    }

    @Then("an email with the subject {string} and the text {string} is sent to {string}")
    public void emailSent(String subject, String text, String email) {
        List<SimpleMailMessage> sent = actor.sentEmails();
        assertThat(sent).hasSize(1);
        assertThat(sent.getFirst().getTo()).containsExactly(email);
        assertThat(sent.getFirst().getSubject()).isEqualTo(subject);
        assertThat(sent.getFirst().getText()).isEqualTo(text.replace("<contactadres van het platform>",
                environment.getRequiredProperty("baropkamp.platform.contact-email")));
    }

    private static ConfirmDialog confirmation(BrowserlessUIContext window) {
        return window.find(ConfirmDialog.class).all().stream().filter(ConfirmDialog::isOpened).findFirst()
                .orElseThrow(() -> new AssertionError("No confirmation is asked for"));
    }

    private boolean platformHost(String email) {
        return jdbcClient.sql("select platform_host from user_account where email = :email").param("email", email)
                .query(Boolean.class).single();
    }

    private List<String> roleChanges(String email) {
        return jdbcClient.sql("""
                select coalesce(actor.email, '') from security_audit_log_entry a
                join user_account u on u.id = a.user_account_id
                left join user_account actor on actor.id = a.actor_id
                where u.email = :email and a.event_type = 'Role Change' and a.details = 'Platform Host'
                  and a.occurred_at >= :since""").param("email", email).param("since", scenarioStart)
                .query(String.class).list();
    }

    private List<Long> groupsOf(String email) {
        return jdbcClient.sql("""
                select n.notification_group from notification n join user_account u on u.id = n.recipient_id
                where u.email = :email and n.platform_level""").param("email", email).query(Long.class).list();
    }
}
