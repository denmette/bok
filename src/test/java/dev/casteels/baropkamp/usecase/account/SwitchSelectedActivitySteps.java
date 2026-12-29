package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.select.Select;
import dev.casteels.baropkamp.account.ui.StaffUserSession;
import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.activity.ActivityRoleType;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;

/**
 * Steps of UC-016 Switch Selected Activity, in the window of {@link SignInSteps}.
 */
public class SwitchSelectedActivitySteps {

    private final SignInSteps signIn;

    public SwitchSelectedActivitySteps(SignInSteps signIn) {
        this.signIn = signIn;
    }

    @When("the Staff User switches to {string}")
    public void select(String activity) {
        BrowserlessUIContext window = signIn.window();
        window.test(selector()).selectItem(activity);
    }

    @Then("the Activities to switch between, under {string}, are {string} and {string}")
    public void lists(String label, String first, String second) {
        Select<ActivityOfStaffUser> selector = selector();
        assertThat(selector.getLabel()).isEqualTo(label);
        assertThat(suggestions()).containsExactlyInAnyOrder(first, second);
    }

    @Then("the only Activity to switch to, under {string}, is {string}")
    public void listsOnly(String label, String only) {
        Select<ActivityOfStaffUser> selector = selector();
        assertThat(selector.getLabel()).isEqualTo(label);
        assertThat(suggestions()).containsExactly(only);
    }

    @Then("{string} is shown as the Selected Activity")
    public void selected(String activity) {
        Select<ActivityOfStaffUser> selector = selector();
        assertThat(selector.getItemLabelGenerator().apply(selector.getValue())).isEqualTo(activity);
    }

    @Then("the role in effect is {string} in {string}")
    public void roleInEffect(String role, String activity) {
        signIn.window();
        // UC-016 BR-001: the permissions in effect are those of the role in the Selected Activity
        assertThat(StaffUserSession.selectedActivity()).hasValueSatisfying(selected -> {
            assertThat(selected.name()).isEqualTo(activity);
            assertThat(selected.role()).isEqualTo(ActivityRoleType.of(role));
        });
    }

    @Then("the Staff User can switch the Activity")
    public void visible() {
        assertThat(selector().isVisible()).isTrue();
    }

    @Then("no Activity is offered to switch to")
    public void notOffered() {
        BrowserlessUIContext window = signIn.window();
        assertThat(window.find(Select.class).withId("activity-selector").exists()).isFalse();
    }

    @SuppressWarnings("unchecked")
    private Select<ActivityOfStaffUser> selector() {
        return signIn.window().find(Select.class).id("activity-selector");
    }

    private List<String> suggestions() {
        return signIn.window().test(selector()).getSuggestions();
    }
}
