package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import dev.casteels.baropkamp.account.UserAccountSummary;
import dev.casteels.baropkamp.account.ui.ResetSecondFactorView;
import dev.casteels.baropkamp.usecase.ActorSteps;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.SimpleMailMessage;

/**
 * Steps of UC-051 Reset Second Factor ({@code features/UC-051-reset-second-factor.feature}).
 */
public class ResetSecondFactorSteps {

    private static final String TEST_DATA = "db/migration/R__uc051_reset_second_factor.sql";
    private static final String STORED_SECOND_FACTOR =
            "v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley";
    // UC-011 BR-007: the moment as in the Invitation, for example "11 januari 2027 om 14:30:12 (Europe/Brussels)"
    private static final DateTimeFormatter MOMENT =
            DateTimeFormatter.ofPattern("d MMMM yyyy 'om' HH:mm:ss '(Europe/Brussels)'", Locale.of("nl", "BE"));

    private final ActorSteps actor;
    private final JdbcClient jdbcClient;
    private final Environment environment;

    private OffsetDateTime scenarioStart;

    public ResetSecondFactorSteps(ActorSteps actor, JdbcClient jdbcClient, Environment environment) {
        this.actor = actor;
        this.jdbcClient = jdbcClient;
        this.environment = environment;
    }

    @Before
    public void startScenario() {
        scenarioStart = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).minusSeconds(1);
    }

    @After("@UC-051")
    public void restoreTestData() {
        jdbcClient.sql("delete from security_audit_log_entry where user_account_id between 900801 and 900803")
                .update();
        try {
            jdbcClient.sql(new ClassPathResource(TEST_DATA).getContentAsString(StandardCharsets.UTF_8)).update();
        }
        catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    @When("the Platform Host opens Reset Second Factor")
    public void platformHostOpens() {
        open();
    }

    @When("they open Reset Second Factor")
    public void open() {
        actor.window().getUI().navigate("second-factor-reset");
    }

    @Then("Reset Second Factor is shown")
    public void shown() {
        assertThat(actor.window().find(ResetSecondFactorView.class).exists()).isTrue();
    }

    @Then("Reset Second Factor is not shown")
    public void notShown() {
        assertThat(actor.window().find(ResetSecondFactorView.class).exists()).isFalse();
    }

    @When("the Platform Host chooses to reset the Second Factor of {string}")
    public void choosesToReset(String email) {
        BrowserlessUIContext window = actor.window();
        window.navigate(ResetSecondFactorView.class);
        window.test(window.find(TextField.class).id("reset-second-factor-search")).setValue(email);
        Grid<UserAccountSummary> grid = window.find(Grid.class).id("reset-second-factor-results");
        var results = window.test(grid);
        for (int row = 0; row < results.size(); row++) {
            if (results.getCellText(row, 1).equals(email)) {
                results.select(row);
                window.test(window.find(Button.class).id("reset-second-factor")).click();
                return;
            }
        }
        throw new AssertionError("No search result " + email);
    }

    @When("the Platform Host resets the Second Factor of {string}")
    public void resets(String email) {
        choosesToReset(email);
        BrowserlessUIContext window = actor.window();
        window.test(window.find(ConfirmDialog.class).all().stream().filter(ConfirmDialog::isOpened).findFirst()
                .orElseThrow()).confirm();
    }

    @Then("the password sign-in method of {string} has no Second Factor and no Recovery Codes")
    public void noSecondFactorNoCodes(String email) {
        assertThat(secondFactor(email)).isNull();
        assertThat(recoveryCodes(email)).isZero();
    }

    @Then("the Second Factor and the {int} Recovery Codes of {string} are unchanged")
    public void unchanged(int codes, String email) {
        assertThat(secondFactor(email)).isEqualTo(STORED_SECOND_FACTOR);
        assertThat(recoveryCodes(email)).isEqualTo(codes);
    }

    @Then("the password, the Passkey, the status and the role of {string} are unchanged")
    public void restUnchanged(String email) {
        assertThat(jdbcClient.sql("""
                select u.status || '|' || m.credential || '|' || (select count(*) from sign_in_method p
                    where p.user_account_id = u.id and p.method_type = 'Passkey')
                    || '|' || (select string_agg(r.role, ',') from activity_role r where r.user_account_id = u.id)
                from user_account u join sign_in_method m on m.user_account_id = u.id and m.method_type = 'Password'
                where u.email = :email""").param("email", email).query(String.class).single())
                .isEqualTo("Active|"
                        + "$argon2id$v=19$m=19456,t=2,p=1$JFRv0dxpQvGWjVMAUmb1Iw$eFuEjAruPHLWeJafi5ND+2nM9bD4MEgwotxfJceyuVg"
                        + "|1|Member");
    }

    @Then("the Security Audit Log records the Second Factor Reset of {string} by {string}")
    public void resetRecorded(String email, String platformHostEmail) {
        assertThat(resetsOf(email)).containsExactly(platformHostEmail);
    }

    @Then("no Second Factor Reset is recorded for {string}")
    public void noResetRecorded(String email) {
        assertThat(resetsOf(email)).isEmpty();
    }

    @Then("the reset email is sent to {string} with the subject {string} and the text {string}")
    public void resetEmailSent(String email, String subject, String text) {
        List<SimpleMailMessage> sent = actor.sentEmails();
        assertThat(sent).hasSize(1);
        assertThat(sent.getFirst().getTo()).containsExactly(email);
        assertThat(sent.getFirst().getSubject()).isEqualTo(subject);
        assertThat(sent.getFirst().getText()).isEqualTo(text
                .replace("<moment>", MOMENT.format(resetMoment(email).atZoneSameInstant(ZoneId.of("Europe/Brussels"))))
                .replace("<contactadres van het platform>",
                        environment.getRequiredProperty("baropkamp.platform.contact-email")));
    }

    private OffsetDateTime resetMoment(String email) {
        return jdbcClient.sql("""
                select a.occurred_at from security_audit_log_entry a join user_account u on u.id = a.user_account_id
                where u.email = :email and a.event_type = 'Second Factor Reset' and a.occurred_at >= :since""")
                .param("email", email).param("since", scenarioStart).query(OffsetDateTime.class).single()
                .truncatedTo(ChronoUnit.SECONDS);
    }

    private String secondFactor(String email) {
        return jdbcClient.sql("""
                select m.second_factor_credential from sign_in_method m join user_account u on u.id = m.user_account_id
                where u.email = :email and m.method_type = 'Password'""").param("email", email)
                .query(String.class).optional().orElse(null);
    }

    private int recoveryCodes(String email) {
        return jdbcClient.sql("""
                select count(*) from recovery_code r join sign_in_method m on m.id = r.sign_in_method_id
                join user_account u on u.id = m.user_account_id where u.email = :email""").param("email", email)
                .query(Integer.class).single();
    }

    private List<String> resetsOf(String email) {
        return jdbcClient.sql("""
                select coalesce(actor.email, '') from security_audit_log_entry a
                join user_account u on u.id = a.user_account_id
                left join user_account actor on actor.id = a.actor_id
                where u.email = :email and a.event_type = 'Second Factor Reset' and a.occurred_at >= :since""")
                .param("email", email).param("since", scenarioStart).query(String.class).list();
    }
}
