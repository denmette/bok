package dev.casteels.baropkamp.usecase.activity;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.RouterLink;
import dev.casteels.baropkamp.account.ui.DashboardView;
import dev.casteels.baropkamp.activity.ui.ConfigureActivitySettingsView;
import dev.casteels.baropkamp.usecase.account.SignInSteps;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Steps of UC-005 Configure Activity Settings ({@code features/UC-005-configure-activity-settings.feature}), in the
 * window of {@link SignInSteps}.
 */
public class ConfigureActivitySettingsSteps {

    private static final String DURATION = "Duur van een barsessie (minuten)";
    private static final String MULTIPLE_UNITS = "Meerdere stuks van een product per verkoop toestaan";
    private static final String POLICY = "Na de activiteit";
    private static final String TIME_ZONE = "Tijdzone";

    private final SignInSteps signIn;
    private final JdbcClient jdbcClient;

    public ConfigureActivitySettingsSteps(SignInSteps signIn, JdbcClient jdbcClient) {
        this.signIn = signIn;
        this.jdbcClient = jdbcClient;
    }

    /** Puts the settings and statuses of the test data back, so every scenario starts from them. */
    @After("@UC-005")
    public void restoreTestData() {
        jdbcClient.sql("""
                update activity set bar_session_duration_minutes = 90, multiple_units_allowed = false,
                    end_of_activity_policy = 'Refund', time_zone = 'Europe/Brussels',
                    status = case id when 905201 then 'Preparation' else 'Active' end
                where id in (905201, 905202)""").update();
        jdbcClient.sql("update user_account set last_selected_activity_id = 905201 where id = 905101").update();
    }

    @When("the Supervisor opens the settings of the Selected Activity")
    public void open() {
        signIn.window().navigate(ConfigureActivitySettingsView.class);
    }

    @When("the Staff User opens the settings by their address")
    public void openByRoute() {
        signIn.window().getUI().navigate("activity/settings");
    }

    @Then("the settings screen {string} shows {string} {int}, {string} off, {string} {string} and {string} {string}")
    public void shows(String title, String durationLabel, int minutes, String multipleLabel, String policyLabel,
            String policy, String timeZoneLabel, String timeZone) {
        BrowserlessUIContext window = signIn.window();
        assertThat(window.findInView(H1.class).single().getText()).isEqualTo(title);
        assertThat(field(IntegerField.class, durationLabel).getValue()).isEqualTo(minutes);
        assertThat(field(Checkbox.class, multipleLabel).getValue()).isFalse();
        assertThat(policyLabel(field(RadioButtonGroup.class, policyLabel))).isEqualTo(policy);
        assertThat(field(ComboBox.class, timeZoneLabel).getValue()).isEqualTo(timeZone);
    }

    @Then("the End-of-Activity Policy offers {string} and {string}")
    public void policies(String refund, String encourageSpending) {
        RadioButtonGroup<Object> policy = policy();
        assertThat(policy.getListDataView().getItems().map(item -> policy.getItemLabelGenerator().apply(item)))
                .containsExactly(refund, encourageSpending);
    }

    @Then("the time zone can be changed")
    public void timeZoneChangeable() {
        assertThat(timeZone().isReadOnly()).isFalse();
    }

    @Then("the time zone {string} is shown without allowing a change, with the message {string}")
    public void timeZoneLocked(String value, String message) {
        assertThat(timeZone().getValue()).isEqualTo(value);
        assertThat(timeZone().isReadOnly()).isTrue();
        assertThat(timeZone().getHelperText()).isEqualTo(message);
    }

    @When("the Supervisor sets the Bar Session duration to {int} minutes, allows multiple units, chooses {string} and the time zone {string}, and saves with {string}")
    public void changeAll(int minutes, String policy, String zone, String save) {
        setDuration(minutes);
        signIn.window().test(field(Checkbox.class, MULTIPLE_UNITS)).click();
        policy().setValue(policy().getListDataView().getItems()
                .filter(item -> policy().getItemLabelGenerator().apply(item).equals(policy)).findFirst().orElseThrow());
        setTimeZone(zone);
        save(save);
    }

    @When("the Supervisor sets the Bar Session duration to {int} minutes and saves with {string}")
    public void changeDuration(int minutes, String save) {
        setDuration(minutes);
        save(save);
    }

    @Given("the Supervisor sets the Bar Session duration to {int} minutes and the time zone {string}")
    public void changeDurationAndTimeZone(int minutes, String zone) {
        setDuration(minutes);
        setTimeZone(zone);
    }

    @When("the Supervisor sets the Bar Session duration to {int} minutes and the time zone {string}, and saves with {string}")
    public void changeDurationAndTimeZoneAndSave(int minutes, String zone, String save) {
        changeDurationAndTimeZone(minutes, zone);
        save(save);
    }

    @Given("the Supervisor sets the Bar Session duration to {int} minutes")
    public void setDuration(int minutes) {
        signIn.window().test(duration()).setValue(minutes);
    }

    @When("the Supervisor sets the Bar Session duration to {string}, allows multiple units and saves with {string}")
    public void changeInvalidDuration(String minutes, String save) {
        IntegerField duration = duration();
        // the field holds what the Supervisor typed; an empty entry is no number
        duration.setValue(minutes.isBlank() ? null : Integer.valueOf(minutes));
        signIn.window().test(field(Checkbox.class, MULTIPLE_UNITS)).click();
        save(save);
    }

    @Given("in a second window of the same session the Staff User switches to {string}")
    public void switchInSecondWindow(String activity) {
        // a second tab: the same session, so the same Selected Activity (UC-016)
        BrowserlessUIContext second = signIn.window().getUser().newWindow();
        second.activate();
        second.navigate(DashboardView.class);
        second.test(second.find(Select.class).id("activity-selector")).selectItem(activity);
    }

    @When("the Supervisor saves with {string}")
    public void save(String save) {
        BrowserlessUIContext window = signIn.window();
        window.test(window.findInView(Button.class).withText(save).single()).click();
    }

    @Given("{string} has become {word} meanwhile")
    public void statusChanged(String activity, String status) {
        jdbcClient.sql("update activity set status = :status where name = :name and id between 905000 and 905999")
                .param("status", status).param("name", activity).update();
    }

    @Then("the Supervisor sees the confirmation {string}")
    public void confirmation(String message) {
        assertThat(toasts()).contains(message);
    }

    @Then("the Supervisor sees the refusal {string}")
    public void refusal(String message) {
        assertThat(toasts()).contains(message);
        assertThat(toasts()).doesNotContain("De instellingen zijn opgeslagen.");
    }

    @Then("the duration is marked with {string}")
    public void durationMarked(String message) {
        assertThat(duration().isInvalid()).isTrue();
        assertThat(duration().getErrorMessage()).isEqualTo(message);
    }

    @Then("the time zone is marked with {string}")
    public void timeZoneMarked(String message) {
        assertThat(timeZone().isInvalid()).isTrue();
        assertThat(timeZone().getErrorMessage()).isEqualTo(message);
    }

    @Then("the message {string} is shown on the settings")
    public void messageOnSettings(String message) {
        assertThat(signIn.window().findInView(Span.class).all().stream()
                .filter(Component::isVisible).filter(span -> span.getParent().map(Component::isVisible).orElse(true))
                .map(Span::getText)).contains(message);
    }

    @Then("the settings {string} {int}, multiple units {word}, {string} and {string} are shown without allowing a change")
    public void readOnly(String durationLabel, int minutes, String multiple, String policy, String zone) {
        assertThat(field(IntegerField.class, durationLabel).getValue()).isEqualTo(minutes);
        assertThat(field(Checkbox.class, MULTIPLE_UNITS).getValue()).isEqualTo(multiple.equals("on"));
        assertThat(policyLabel(policy())).isEqualTo(policy);
        assertThat(timeZone().getValue()).isEqualTo(zone);
        assertThat(List.of(duration().isReadOnly(), field(Checkbox.class, MULTIPLE_UNITS).isReadOnly(),
                policy().isReadOnly(), timeZone().isReadOnly())).containsOnly(true);
        assertThat(signIn.window().findInView(Button.class).withText("Opslaan").all())
                .noneMatch(Component::isVisible);
    }

    @Then("{string} has a Bar Session duration of {int} minutes, multiple units {word} allowed, the End-of-Activity Policy {string} and the time zone {string}")
    public void stored(String activity, int minutes, String not, String policy, String zone) {
        stored(activity, minutes, policy, zone, false);
    }

    @Then("{string} has a Bar Session duration of {int} minutes, multiple units allowed, the End-of-Activity Policy {string} and the time zone {string}")
    public void storedAllowed(String activity, int minutes, String policy, String zone) {
        stored(activity, minutes, policy, zone, true);
    }

    @Then("the menu offers {string} under {string}")
    public void menuUnder(String entry, String section) {
        Span heading = signIn.window().find(Span.class).withClassName("bok-nav-section").withText(section).single();
        List<Component> navigation = heading.getParent().orElseThrow().getChildren().toList();
        List<Component> after = navigation.subList(navigation.indexOf(heading) + 1, navigation.size());
        List<String> entries = after.stream().takeWhile(RouterLink.class::isInstance)
                .map(link -> ((RouterLink) link).getText()).toList();
        assertThat(entries).contains(entry);
    }

    @Then("the menu does not offer {string}")
    public void menuWithout(String entry) {
        assertThat(signIn.window().find(RouterLink.class).withText(entry).exists()).isFalse();
    }

    @Then("the settings of the Selected Activity are not shown")
    public void notShown() {
        assertThat(signIn.window().find(ConfigureActivitySettingsView.class).exists()).isFalse();
    }

    private void stored(String activity, int minutes, String policy, String zone, boolean multipleUnits) {
        assertThat(jdbcClient.sql("""
                select bar_session_duration_minutes, multiple_units_allowed, end_of_activity_policy, time_zone
                from activity where name = :name and id between 905000 and 905999""").param("name", activity)
                .query((row, n) -> List.of(row.getInt(1), row.getBoolean(2), row.getString(3), row.getString(4)))
                .single()).isEqualTo(List.of(minutes, multipleUnits, policy, zone));
    }

    private void setTimeZone(String zone) {
        ComboBox<String> timeZone = timeZone();
        if (timeZone.getListDataView().getItems().anyMatch(zone::equals)) {
            signIn.window().test(timeZone).selectItem(zone);
        }
        else {
            // UC-005 A3: a name the list does not hold, typed by the Supervisor (the list allows a typed value)
            timeZone.setValue(zone);
        }
    }

    private List<String> toasts() {
        BrowserlessUIContext window = signIn.window();
        return window.find(Notification.class).all().stream().map(n -> window.test(n).getText()).toList();
    }

    private String policyLabel(RadioButtonGroup<Object> group) {
        return group.getItemLabelGenerator().apply(group.getValue());
    }

    private IntegerField duration() {
        return field(IntegerField.class, DURATION);
    }

    @SuppressWarnings("unchecked")
    private RadioButtonGroup<Object> policy() {
        return field(RadioButtonGroup.class, POLICY);
    }

    @SuppressWarnings("unchecked")
    private ComboBox<String> timeZone() {
        return field(ComboBox.class, TIME_ZONE);
    }

    private <T extends Component> T field(Class<T> type, String label) {
        return signIn.window().findInView(type).withCaption(label).single();
    }
}
