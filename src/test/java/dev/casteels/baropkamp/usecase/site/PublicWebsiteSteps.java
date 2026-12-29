package dev.casteels.baropkamp.usecase.site;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.RouterLink;
import dev.casteels.baropkamp.account.ui.SignInView;
import dev.casteels.baropkamp.booking.ui.ActivityRegistrationRequestView;
import dev.casteels.baropkamp.site.ui.HomeView;
import dev.casteels.baropkamp.site.ui.PrivacyView;
import dev.casteels.baropkamp.usecase.ActorSteps;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Steps of UC-047 Visit Public Website and UC-036 Read Privacy Information: they open the pages of the public
 * website without a User Account, read their texts and use the steps, the Wallet demo and the questions.
 */
public class PublicWebsiteSteps {

    private static final List<String> MENU = List.of("Home", "Hoe het werkt", "Voor de leiding", "Vragen");

    private final ActorSteps actor;

    public PublicWebsiteSteps(ActorSteps actor) {
        this.actor = actor;
    }

    @When("the Requester opens the home page")
    public void opensHomePage() {
        window().getUI().navigate("");
        assertThat(window().find(HomeView.class).exists()).as("home page").isTrue();
    }

    @When("the Requester opens the page {string}")
    public void opensPage(String page) {
        opensHomePage();
        window().getUI().navigate(menuLink(page).getHref());
    }

    @When("the Requester opens the Privacy Information")
    public void opensPrivacyInformation() {
        window().getUI().navigate("privacy");
        privacyInformationIsShown();
    }

    @When("the Requester chooses {string}")
    public void chooses(String choice) {
        List<Button> buttons = window().find(Button.class).withText(choice).all();
        if (!buttons.isEmpty()) {
            window().test(buttons.getFirst()).click();
            return;
        }
        RouterLink link = window().find(RouterLink.class).withText(choice).all().getFirst();
        window().getUI().navigate(link.getHref());
    }

    @When("the Requester chooses {string} in the menu")
    public void choosesInMenu(String choice) {
        Button button = window().find(Button.class).id(choice.equals("Aanmelden") ? "site-sign-in" : "site-request");
        assertThat(button.getText()).isEqualTo(choice);
        window().test(button).click();
    }

    @When("the Requester chooses the name {string} in the menu")
    public void choosesBrand(String name) {
        RouterLink brand = window().find(RouterLink.class).withClassName("bok-site-brand").single();
        assertThat(brand.getElement().getTextRecursively()).isEqualTo(name);
        window().getUI().navigate(brand.getHref());
    }

    @When("the Staff User chooses {string} in the navigation of the operational application")
    public void choosesInNavigation(String item) {
        window().getUI().navigate("app");
        RouterLink link = window().find(RouterLink.class).withText(item).all().getFirst();
        window().getUI().navigate(link.getHref());
    }

    @When("the Requester chooses step {int}")
    public void choosesStep(int step) {
        window().test(window().find(NativeButton.class).id("how-step-" + step)).click();
    }

    @When("the Requester chooses the role {string} in the demo")
    public void choosesRole(String role) {
        window().test(window().find(NativeButton.class).withText(role).single()).click();
    }

    @When("the Requester chooses the product {string} in the demo")
    public void choosesProduct(String product) {
        window().test(product(product)).click();
    }

    @When("the Requester confirms the sale in the demo")
    public void confirmsSale() {
        window().test(window().find(Button.class).id("demo-confirm")).click();
    }

    @When("the Requester sells {string} {int} times in the demo")
    public void sells(String product, int times) {
        for (int i = 0; i < times; i++) {
            choosesProduct(product);
            confirmsSale();
        }
    }

    @When("the Requester opens the question {string}")
    public void opensQuestion(String question) {
        window().test(window().find(Accordion.class).id("faq-questions")).openDetails(question);
    }

    @Then("the page shows the heading {string}")
    public void pageShowsHeading(String heading) {
        assertThat(window().find(H1.class).single().getText()).isEqualTo(heading);
    }

    @Then("the page shows the text {string}")
    public void pageShowsText(String text) {
        assertThat(texts()).contains(text);
    }

    @Then("the home page shows these sections:")
    public void homePageShowsSections(List<String> sections) {
        assertThat(window().find(H2.class).all().stream().map(H2::getText)).containsExactlyElementsOf(sections);
    }

    @Then("the home page shows these steps:")
    public void homePageShowsSteps(DataTable steps) {
        titlesWithTexts(steps, "title", "text");
    }

    @Then("the page shows these blocks:")
    public void pageShowsBlocks(DataTable blocks) {
        titlesWithTexts(blocks, "title", "text");
    }

    @Then("the home page offers {string} as the main choice and {string}")
    public void homePageOffers(String first, String second) {
        Button request = window().find(Button.class).id("home-request");
        Button how = window().find(Button.class).id("home-how");
        assertThat(request.getText()).isEqualTo(first);
        assertThat(how.getText()).isEqualTo(second);
        // UC-047 BR-002: the request is the main choice
        assertThat(request.getThemeNames()).contains("primary");
        assertThat(how.getThemeNames()).doesNotContain("primary");
    }

    @Then("the menu offers {string}, {string}, {string} and {string}, with {string} and {string}")
    public void menuOffers(String home, String how, String staff, String faq, String signIn, String request) {
        assertThat(window().find(RouterLink.class).withClassName("bok-site-nav-link").all().stream()
            .map(RouterLink::getText)).containsExactly(home, how, staff, faq);
        assertThat(window().find(Button.class).id("site-sign-in").getText()).isEqualTo(signIn);
        Button main = window().find(Button.class).id("site-request");
        assertThat(main.getText()).isEqualTo(request);
        assertThat(main.getThemeNames()).contains("primary");
    }

    @Then("the menu marks {string}")
    public void menuMarks(String page) {
        for (String item : MENU) {
            assertThat(menuLink(item).getElement().hasAttribute("highlight")).as(item).isEqualTo(item.equals(page));
        }
    }

    @Then("the choice {string} opens and closes the menu")
    public void menuButtonToggles(String label) {
        Button toggle = window().find(Button.class).id("site-menu-toggle");
        Header header = window().find(Header.class).single();
        assertThat(toggle.getElement().getAttribute("aria-label")).isEqualTo(label);
        assertThat(toggle.getElement().getAttribute("aria-expanded")).isEqualTo("false");
        window().test(toggle).click();
        assertThat(toggle.getElement().getAttribute("aria-expanded")).isEqualTo("true");
        assertThat(header.hasClassName("bok-site-menu-open")).isTrue();
        window().test(toggle).click();
        assertThat(toggle.getElement().getAttribute("aria-expanded")).isEqualTo("false");
        assertThat(header.hasClassName("bok-site-menu-open")).isFalse();
    }

    @Then("no text of the page contains {string}, {string} or {string}")
    public void pageDoesNotMention(String first, String second, String third) {
        String text = currentView().getElement().getTextRecursively().toLowerCase();
        assertThat(text).doesNotContain(first, second, third);
    }

    @Then("the page asks the Requester for no data")
    public void pageAsksNoData() {
        assertThat(descendants(currentView()).filter(HasValue.class::isInstance)).isEmpty();
    }

    @Then("step {int} is chosen with {string}, {string} and {string}")
    public void stepIsChosen(int step, String position, String title, String text) {
        for (int i = 1; i <= 5; i++) {
            assertThat(window().find(NativeButton.class).id("how-step-" + i).getElement().getAttribute("aria-pressed"))
                .as("step " + i).isEqualTo(String.valueOf(i == step));
        }
        assertThat(window().find(Paragraph.class).id("how-position").getText()).isEqualTo(position);
        assertThat(window().find(H2.class).id("how-title").getText()).isEqualTo(title);
        assertThat(window().find(Paragraph.class).id("how-text").getText()).isEqualTo(text);
    }

    @Then("step {int} shows the title {string} and the short line {string}")
    public void stepShowsTitle(int step, String title, String shortLine) {
        NativeButton choice = window().find(NativeButton.class).id("how-step-" + step);
        assertThat(window().find(Span.class, choice).withClassName("bok-site-step-title").single().getText())
            .isEqualTo(title);
        assertThat(window().find(Span.class, choice).withClassName("bok-site-step-short").single().getText())
            .isEqualTo(shortLine);
    }

    @Then("{string} cannot be chosen")
    public void cannotBeChosen(String choice) {
        assertThat(window().find(Button.class).withText(choice).single().isEnabled()).isFalse();
    }

    @Then("the demo shows {string} with a balance of {string}")
    public void demoShowsParticipant(String participant, String balance) {
        assertThat(texts()).contains(participant);
        demoShowsBalance(balance);
    }

    @Then("the demo shows a balance of {string}")
    public void demoShowsBalance(String balance) {
        assertThat(window().find(Span.class).id("demo-balance").getText()).isEqualTo(balance);
    }

    @Then("the demo shows a balance of {string} and the message {string}")
    public void demoShowsBalanceAndMessage(String balance, String message) {
        demoShowsBalance(balance);
        assertThat(window().find(Paragraph.class).id("demo-message").getText()).isEqualTo(message);
    }

    @Then("the demo has the role {string} chosen out of {string}, {string} and {string}")
    public void demoHasRole(String chosen, String first, String second, String third) {
        List<NativeButton> roles = window().find(NativeButton.class).all().stream()
            .filter(button -> button.getId().orElse("").startsWith("demo-role-")).toList();
        assertThat(roles.stream().map(NativeButton::getText)).containsExactly(first, second, third);
        for (NativeButton role : roles) {
            assertThat(role.getElement().getAttribute("aria-pressed")).as(role.getText())
                .isEqualTo(String.valueOf(role.getText().equals(chosen)));
        }
    }

    @Then("the demo offers the products {string} for {string}, {string} for {string} and {string} for {string}")
    public void demoOffersProducts(String first, String firstPrice, String second, String secondPrice, String third,
            String thirdPrice) {
        String[][] expected = { { first, firstPrice }, { second, secondPrice }, { third, thirdPrice } };
        for (int i = 0; i < expected.length; i++) {
            assertThat(spans(window().find(NativeButton.class).id("demo-product-" + (i + 1))))
                .containsExactly(expected[i]);
        }
    }

    @Then("the demo shows these movements:")
    public void demoShowsMovements(DataTable movements) {
        assertThat(movementRows()).containsExactlyElementsOf(
                movements.asMaps().stream().map(row -> List.of(row.get("movement"), row.get("amount"))).toList());
    }

    @Then("the newest movement of the demo is {string} for {string}")
    public void newestMovement(String movement, String amount) {
        assertThat(movementRows().getFirst()).containsExactly(movement, amount);
    }

    @Then("the sale reads {string} and cannot be chosen")
    public void saleCannotBeChosen(String text) {
        Button confirm = window().find(Button.class).id("demo-confirm");
        assertThat(confirm.getText()).isEqualTo(text);
        assertThat(confirm.isEnabled()).isFalse();
    }

    @Then("the sale reads {string}")
    public void saleReads(String text) {
        Button confirm = window().find(Button.class).id("demo-confirm");
        assertThat(confirm.getText()).isEqualTo(text);
        assertThat(confirm.isEnabled()).isTrue();
    }

    @Then("the page shows these questions:")
    public void pageShowsQuestions(DataTable questions) {
        List<AccordionPanel> panels = panels();
        List<Map<String, String>> rows = questions.asMaps();
        assertThat(panels).hasSize(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            assertThat(panels.get(i).getSummaryText()).isEqualTo(rows.get(i).get("question"));
            assertThat(window().find(Paragraph.class, panels.get(i)).single().getText())
                .isEqualTo(rows.get(i).get("answer"));
        }
    }

    @Then("only the question {string} is open")
    public void onlyQuestionOpen(String question) {
        Accordion accordion = window().find(Accordion.class).id("faq-questions");
        for (AccordionPanel panel : panels()) {
            assertThat(window().test(accordion).isOpen(panel.getSummaryText())).as(panel.getSummaryText())
                .isEqualTo(panel.getSummaryText().equals(question));
        }
    }

    @Then("the public form of the Activity Registration Request is shown")
    public void requestFormIsShown() {
        assertThat(window().find(ActivityRegistrationRequestView.class).exists()).isTrue();
    }

    @Then("the home page is shown")
    public void homePageIsShown() {
        assertThat(window().find(HomeView.class).exists()).as("home page").isTrue();
    }

    @Then("the drawing of step {int} is shown")
    public void drawingOfStepIsShown(int step) throws ReflectiveOperationException {
        Div drawing = window().find(Div.class).withClassName("bok-site-step-drawing").single();
        assertThat(drawing.getChildren().map(child -> ((Html) child).getInnerHtml()))
            .containsExactly(stepDrawing(step));
        for (int other = 1; other <= 5; other++) {
            if (other != step) {
                assertThat(stepDrawing(other)).as("drawing of step " + other).isNotEqualTo(stepDrawing(step));
            }
        }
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
            .filter(component -> component instanceof Paragraph || component instanceof ListItem)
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

    private void titlesWithTexts(DataTable table, String titleColumn, String textColumn) {
        List<String> titles = window().find(H3.class).all().stream().map(H3::getText).toList();
        for (Map<String, String> row : table.asMaps()) {
            assertThat(titles).contains(row.get(titleColumn));
            assertThat(texts()).contains(row.get(textColumn));
        }
    }

    // Drawings is package-private in site.ui; the test reads the drawing the view is meant to swap in
    private static String stepDrawing(int step) throws ReflectiveOperationException {
        Method method = Class.forName("dev.casteels.baropkamp.site.ui.Drawings").getDeclaredMethod("step", int.class);
        method.setAccessible(true);
        return ((Html) method.invoke(null, step)).getInnerHtml();
    }

    private RouterLink menuLink(String text) {
        return window().find(RouterLink.class).withClassName("bok-site-nav-link").withText(text).single();
    }

    private NativeButton product(String name) {
        return window().find(NativeButton.class).all().stream()
            .filter(button -> button.getId().orElse("").startsWith("demo-product-"))
            .filter(button -> spans(button).getFirst().equals(name)).findFirst().orElseThrow();
    }

    private List<List<String>> movementRows() {
        return window().find(ListItem.class).all().stream()
            .filter(item -> item.getParent().flatMap(Component::getId).filter("demo-movements"::equals).isPresent())
            .map(PublicWebsiteSteps::spans).toList();
    }

    private List<AccordionPanel> panels() {
        return window().find(Accordion.class).id("faq-questions").getChildren()
            .filter(AccordionPanel.class::isInstance).map(AccordionPanel.class::cast).toList();
    }

    private static List<String> spans(Component component) {
        return component.getChildren().filter(Span.class::isInstance).map(child -> ((Span) child).getText()).toList();
    }

    private List<String> texts() {
        return Stream.concat(window().find(Paragraph.class).all().stream().map(Paragraph::getText),
                window().find(Span.class).all().stream().map(Span::getText)).toList();
    }

    private Component currentView() {
        HasElement view = window().getCurrentView();
        return (Component) view;
    }

    private static Stream<Component> descendants(Component component) {
        return Stream.concat(Stream.of(component),
                component.getChildren().flatMap(PublicWebsiteSteps::descendants));
    }

    private BrowserlessUIContext window() {
        return actor.window();
    }
}
