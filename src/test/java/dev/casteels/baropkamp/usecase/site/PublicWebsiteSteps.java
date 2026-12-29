package dev.casteels.baropkamp.usecase.site;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.RouterLink;
import dev.casteels.baropkamp.account.ui.SignInView;
import dev.casteels.baropkamp.booking.ui.ActivityRegistrationRequestView;
import dev.casteels.baropkamp.site.ui.HomeView;
import dev.casteels.baropkamp.site.ui.PrivacyView;
import dev.casteels.baropkamp.usecase.ActorSteps;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Steps of UC-047 Visit Public Website and UC-036 Read Privacy Information: they open the home page and the
 * Privacy Information without a User Account and read their texts.
 */
public class PublicWebsiteSteps {

    private final ActorSteps actor;

    public PublicWebsiteSteps(ActorSteps actor) {
        this.actor = actor;
    }

    @When("the Requester opens the home page")
    public void opensHomePage() {
        window().getUI().navigate("");
        assertThat(window().find(HomeView.class).exists()).as("home page").isTrue();
    }

    @When("the Requester opens the Privacy Information")
    public void opensPrivacyInformation() {
        window().getUI().navigate("privacy");
        privacyInformationIsShown();
    }

    @When("the Requester chooses {string} on the home page")
    public void choosesOnHomePage(String choice) {
        List<Button> buttons = window().find(Button.class).withText(choice).all();
        if (!buttons.isEmpty()) {
            window().test(buttons.getFirst()).click();
            return;
        }
        RouterLink link = window().find(RouterLink.class).withText(choice).all().getFirst();
        window().getUI().navigate(link.getHref());
    }

    @When("the Staff User chooses {string} in the navigation of the operational application")
    public void choosesInNavigation(String item) {
        window().getUI().navigate("app");
        RouterLink link = window().find(RouterLink.class).withText(item).all().getFirst();
        window().getUI().navigate(link.getHref());
    }

    @Then("the home page shows the heading {string}")
    public void homePageShowsHeading(String heading) {
        assertThat(window().find(H1.class).single().getText()).isEqualTo(heading);
    }

    @Then("the home page shows the text {string}")
    public void homePageShowsText(String text) {
        assertThat(paragraphs()).contains(text);
    }

    @Then("the home page shows these sections:")
    public void homePageShowsSections(List<String> sections) {
        assertThat(window().find(H2.class).all().stream().map(H2::getText)).containsExactlyElementsOf(sections);
    }

    @Then("the home page shows these steps:")
    public void homePageShowsSteps(DataTable steps) {
        List<String> titles = window().find(H3.class).all().stream().map(H3::getText).toList();
        for (Map<String, String> step : steps.asMaps()) {
            assertThat(titles).contains(step.get("title"));
            assertThat(paragraphs()).contains(step.get("text"));
        }
    }

    @Then("the home page shows these questions:")
    public void homePageShowsQuestions(DataTable questions) {
        List<String> titles = window().find(H3.class).all().stream().map(H3::getText).toList();
        for (Map<String, String> question : questions.asMaps()) {
            assertThat(titles).contains(question.get("question"));
            assertThat(paragraphs()).contains(question.get("answer"));
        }
    }

    @Then("the home page offers {string} as the main choice and {string}")
    public void homePageOffers(String first, String second) {
        assertThat(window().find(Button.class).id("home-request").getText()).isEqualTo(first);
        assertThat(window().find(Button.class).id("home-sign-in").getText()).isEqualTo(second);
        // UC-047 BR-002: the request is the main choice, the sign-in is not
        assertThat(window().find(Button.class).id("home-request").getThemeNames()).contains("primary");
        assertThat(window().find(Button.class).id("home-sign-in").getThemeNames()).doesNotContain("primary");
    }

    @Then("no text of the home page contains {string}, {string} or {string}")
    public void homePageDoesNotMention(String first, String second, String third) {
        String text = window().find(HomeView.class).single().getElement().getTextRecursively().toLowerCase();
        assertThat(text).doesNotContain(first, second, third);
    }

    @Then("the home page asks the Requester for no data")
    public void homePageAsksNoData() {
        assertThat(descendants(window().find(HomeView.class).single()).filter(HasValue.class::isInstance))
            .isEmpty();
    }

    @Then("the public form of the Activity Registration Request is shown")
    public void requestFormIsShown() {
        assertThat(window().find(ActivityRegistrationRequestView.class).exists()).isTrue();
    }

    @Then("the sign-in of the operational application is shown")
    public void signInIsShown() {
        assertThat(window().find(SignInView.class).exists()).isTrue();
    }

    @Then("the Privacy Information is shown")
    public void privacyInformationIsShown() {
        assertThat(window().find(PrivacyView.class).exists()).as("Privacy Information").isTrue();
    }

    @Then("the Privacy Information has the title {string}")
    public void privacyInformationHasTitle(String title) {
        assertThat(window().find(H1.class).single().getText()).isEqualTo(title);
    }

    @Then("the Privacy Information shows the text {string}")
    public void privacyInformationShowsText(String text) {
        List<String> texts = descendants(window().find(PrivacyView.class).single())
            .filter(component -> component instanceof Paragraph
                    || component instanceof ListItem)
            .map(component -> component.getElement().getTextRecursively())
            .toList();
        assertThat(texts).contains(text);
    }

    @Then("the Privacy Information shows these sections, one after the other:")
    public void privacyInformationShowsSections(List<String> sections) {
        assertThat(window().find(H2.class).all().stream().map(H2::getText)).containsExactlyElementsOf(sections);
    }

    @Then("{string} writes an email to {string}")
    public void writesEmail(String text, String address) {
        Anchor link = window().find(Anchor.class).withText(text).all().getFirst();
        assertThat(link.getHref()).isEqualTo("mailto:" + address);
    }

    @Then("{string} opens the Privacy Information")
    public void opensPrivacy(String text) {
        RouterLink link = window().find(RouterLink.class).withText(text).all().getFirst();
        window().getUI().navigate(link.getHref());
        privacyInformationIsShown();
    }

    private List<String> paragraphs() {
        return window().find(Paragraph.class).all().stream().map(Paragraph::getText).toList();
    }

    private static Stream<Component> descendants(Component component) {
        return Stream.concat(Stream.of(component),
                component.getChildren().flatMap(PublicWebsiteSteps::descendants));
    }

    private BrowserlessUIContext window() {
        return actor.window();
    }
}
