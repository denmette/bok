package dev.casteels.baropkamp.usecase.activity;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.textfield.TextField;
import dev.casteels.baropkamp.activity.ui.CreateActivityView;
import dev.casteels.baropkamp.usecase.ActorSteps;
import io.cucumber.java.After;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Steps of UC-003 Create Activity ({@code features/UC-003-create-activity.feature}), and the steps on a new
 * Activity that UC-002 shares.
 */
public class CreateActivitySteps {

    private static final ZoneId PLATFORM_ZONE = ZoneId.of("Europe/Brussels");

    private final ActorSteps actor;
    private final JdbcClient jdbcClient;
    private final OffsetDateTime scenarioStart = OffsetDateTime.now().minusSeconds(1);
    private final Set<String> enteredNames = new LinkedHashSet<>();
    private String lastName;

    public CreateActivitySteps(ActorSteps actor, JdbcClient jdbcClient) {
        this.actor = actor;
        this.jdbcClient = jdbcClient;
    }

    @After
    public void removeCreatedActivities() {
        for (String name : enteredNames) {
            jdbcClient.sql("delete from activity where name = :name and id < 900000").param("name", name).update();
        }
    }

    @When("the Platform Host creates the Activity {string} at {string} from {int} to {int} days from today")
    public void createActivity(String name, String location, int startDays, int endDays) {
        LocalDate today = today();
        create(name, location, today.plusDays(startDays), today.plusDays(endDays));
    }

    @When("the Platform Host creates an Activity without any details")
    public void createActivityWithoutDetails() {
        create("", "", null, null);
    }

    @When("the Platform Host creates an Activity with a name of {int} characters and a location of {int} characters")
    public void createActivityOfLength(int nameLength, int locationLength) {
        LocalDate start = today().plusDays(30);
        create("N".repeat(nameLength), "L".repeat(locationLength), start, start.plusDays(2));
    }

    private void create(String name, String location, LocalDate start, LocalDate end) {
        BrowserlessUIContext window = actor.window();
        window.navigate(CreateActivityView.class);
        lastName = name;
        enteredNames.add(name);
        window.test(name()).setValue(name);
        window.test(location()).setValue(location);
        window.test(startDate()).setValue(start);
        window.test(endDate()).setValue(end);
        window.test(window.find(Button.class).id("create-activity")).click();
    }

    @When("the Platform Host opens Create Activity")
    public void openCreateActivity() {
        actor.window().getUI().navigate("activities/new");
    }

    @Then("the form {string} is shown, confirmed with {string}")
    public void formIsShown(String title, String confirmation) {
        BrowserlessUIContext window = actor.window();
        assertThat(window.find(H1.class).single().getText()).isEqualTo(title);
        assertThat(window.find(Button.class).id("create-activity").getText()).isEqualTo(confirmation);
    }

    @When("they open Create Activity")
    public void theyOpenCreateActivity() {
        openCreateActivity();
    }

    @Then("Create Activity is shown")
    public void createActivityIsShown() {
        assertThat(actor.window().find(CreateActivityView.class).exists()).isTrue();
    }

    @Then("Create Activity is not shown")
    public void createActivityIsNotShown() {
        assertThat(actor.window().find(CreateActivityView.class).exists()).isFalse();
    }

    @Then("the Activity {string} exists in status Preparation at {string} from {int} to {int} days from today")
    public void activityExists(String name, String location, int startDays, int endDays) {
        LocalDate today = today();
        assertThat(jdbcClient.sql("select status || '|' || location || '|' || planned_start_date || '|'"
                + " || planned_end_date from activity where name = :name").param("name", name).query(String.class)
                .single()).isEqualTo("Preparation|" + location + "|" + today.plusDays(startDays) + "|"
                        + today.plusDays(endDays));
    }

    @Then("an Activity with that name exists in status Preparation")
    public void activityWithThatNameExists() {
        assertThat(jdbcClient.sql("select status from activity where name = :name").param("name", lastName)
                .query(String.class).single()).isEqualTo("Preparation");
    }

    @Then("the Activity {string} was created without an Activity Registration Request")
    public void createdWithoutRequest(String name) {
        assertThat(jdbcClient.sql("select registration_request_id is null from activity where name = :name")
                .param("name", name).query(Boolean.class).single()).isTrue();
    }

    @Then("the Activity {string} has no Primary Supervisor")
    public void noPrimarySupervisor(String name) {
        assertThat(rolesAndPendingAssignments(name, "and role = 'Primary Supervisor'")).isZero();
    }

    @Then("nobody holds a role in the Activity {string}")
    public void nobodyHoldsARole(String name) {
        assertThat(rolesAndPendingAssignments(name, "")).isZero();
    }

    private int rolesAndPendingAssignments(String name, String role) {
        String activity = "activity_id = (select id from activity where name = :name)";
        return jdbcClient.sql("select (select count(*) from activity_role where " + activity + " " + role
                + ") + (select count(*) from pending_assignment where " + activity + " " + role + ")")
                .param("name", name).query(Integer.class).single();
    }

    @Then("the Activity {string} has a Bar Session duration of {int} minutes and the time zone {string}")
    public void barSessionAndTimeZone(String name, int minutes, String timeZone) {
        assertThat(jdbcClient.sql("select bar_session_duration_minutes || '|' || time_zone from activity"
                + " where name = :name").param("name", name).query(String.class).single())
                .isEqualTo(minutes + "|" + timeZone);
    }

    @Then("the Activity {string} allows one unit of a Product per Sale and refunds remaining balance")
    public void oneUnitAndRefund(String name) {
        assertThat(jdbcClient.sql("select multiple_units_allowed || '|' || end_of_activity_policy from activity"
                + " where name = :name").param("name", name).query(String.class).single())
                .isEqualTo("false|Refund");
    }

    @Then("the name, the location, the planned start date and the planned end date are each marked with {string}")
    public void allMarked(String message) {
        assertMarked(name(), message);
        assertMarked(location(), message);
        assertMarked(startDate(), message);
        assertMarked(endDate(), message);
    }

    @Then("the name is marked with {string}")
    public void nameMarked(String message) {
        assertMarked(name(), message);
    }

    @Then("the location is marked with {string}")
    public void locationMarked(String message) {
        assertMarked(location(), message);
    }

    @Then("the planned start date is marked with {string}")
    public void startDateMarked(String message) {
        assertMarked(startDate(), message);
    }

    @Then("the planned end date is marked with {string}")
    public void endDateMarked(String message) {
        assertMarked(endDate(), message);
    }

    @Then("no Activity is created")
    public void noActivityCreated() {
        assertThat(jdbcClient.sql("select count(*) from activity where id < 900000 and created_at >= :start")
                .param("start", scenarioStart).query(Integer.class).single()).isZero();
    }

    @Then("no Activity {string} exists")
    public void noActivityExists(String name) {
        assertThat(jdbcClient.sql("select count(*) from activity where name = :name").param("name", name)
                .query(Integer.class).single()).isZero();
    }

    private static void assertMarked(HasValidation field, String message) {
        assertThat(field.isInvalid()).as("marked").isTrue();
        assertThat(field.getErrorMessage()).isEqualTo(message);
    }

    private TextField name() {
        return actor.window().find(TextField.class).withCaption("Naam van de activiteit").single();
    }

    private TextField location() {
        return actor.window().find(TextField.class).withCaption("Locatie").single();
    }

    private DatePicker startDate() {
        return actor.window().find(DatePicker.class).withCaption("Geplande startdatum").single();
    }

    private DatePicker endDate() {
        return actor.window().find(DatePicker.class).withCaption("Geplande einddatum").single();
    }

    private static LocalDate today() {
        return LocalDate.now(PLATFORM_ZONE);
    }
}
