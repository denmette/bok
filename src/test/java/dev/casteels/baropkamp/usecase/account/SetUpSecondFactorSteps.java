package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.TextField;
import dev.casteels.baropkamp.account.ui.SetUpSecondFactorView;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Steps of UC-046 Set Up Second Factor, driving the screens in the window of {@link SignInSteps}.
 */
public class SetUpSecondFactorSteps {

    private final SignInSteps signIn;
    private final JdbcClient jdbcClient;

    private OffsetDateTime scenarioStart;
    private String secret;
    private String newSecondFactor;

    public SetUpSecondFactorSteps(SignInSteps signIn, JdbcClient jdbcClient) {
        this.signIn = signIn;
        this.jdbcClient = jdbcClient;
    }

    @Before
    public void startScenario() {
        scenarioStart = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).minusSeconds(1);
    }

    @Given("{string} has signed in with a password without a Second Factor")
    public void signedInWithoutSecondFactor(String email) {
        signIn.signInWithRightPasswordOnly(email);
    }

    @Given("{string} has signed in")
    public void signedIn(String email) {
        signIn.signInAs(email);
    }

    @Given("{string} has set up a Second Factor")
    public void hasSetUp(String email) {
        signedInWithoutSecondFactor(email);
        signIn.chooseOnReminder("Nu instellen");
        enterCodeOfSecretShown();
        newSecondFactor = secret;
    }

    @When("the Staff User chooses {string} on the screen")
    public void chooseOnScreen(String choice) {
        BrowserlessUIContext window = signIn.window();
        window.test(window.findInView(Button.class).withText(choice).single()).click();
    }

    @When("the Staff User opens the setup of two-step verification")
    public void openSetUp() {
        signIn.window().getUI().navigate(SetUpSecondFactorView.class);
    }

    @When("the Staff User enters the verification code of the secret shown")
    public void enterCodeOfSecretShown() {
        enterCodeFrom(0);
    }

    @When("the Staff User enters the code of the secret shown from {int} periods of 30 seconds")
    public void enterCodeFrom(int offset) {
        secret = secretShown();
        enter(SignInSteps.code(secret, offset));
    }

    @When("the Staff User enters a wrong verification code for the secret shown")
    public void enterWrongCode() {
        secret = secretShown();
        enter(SignInSteps.code(secret, 20));
    }

    @When("the Staff User enters the code of the new Second Factor")
    public void enterCodeOfNewSecondFactor() {
        signIn.enterCode(SignInSteps.code(newSecondFactor, 0));
    }

    @When("the Staff User chooses {string} in the setup")
    public void chooseInSetUp(String choice) {
        BrowserlessUIContext window = signIn.window();
        SetUpSecondFactorView view = window.find(SetUpSecondFactorView.class).single();
        window.test(window.find(Button.class, view).withText(choice).single()).click();
    }

    @Then("the setup shows the secret as a code to scan and as text to type")
    public void secretShownTwice() {
        BrowserlessUIContext window = signIn.window();
        assertThat(window.find(Image.class).id("second-factor-qr-code").getSrc()).startsWith("data:image/svg+xml");
        // UC-046 BR-003: a standard secret, 32 characters of the base-32 alphabet
        assertThat(secretShown()).matches("[A-Z2-7]{32}");
    }

    @Then("the setup shows the instruction {string}")
    public void instructionShown(String text) {
        assertThat(paragraphsOfSetUp()).contains(text);
    }

    @Then("the setup shows the help text {string}")
    public void helpShown(String text) {
        assertThat(paragraphsOfSetUp()).contains(text);
    }

    @Then("the setup offers the choice {string}")
    public void choiceOffered(String choice) {
        BrowserlessUIContext window = signIn.window();
        SetUpSecondFactorView view = window.find(SetUpSecondFactorView.class).single();
        assertThat(window.find(Button.class, view).withText(choice).exists()).isTrue();
    }

    @Then("two-step verification is confirmed with {string}")
    public void messageShown(String message) {
        BrowserlessUIContext window = signIn.window();
        assertThat(window.test(window.find(Notification.class).single()).getText()).isEqualTo(message);
    }

    @Then("the verification code is marked with the message {string}")
    public void codeMarked(String message) {
        TextField code = codeField();
        assertThat(code.isInvalid()).isTrue();
        assertThat(code.getErrorMessage()).isEqualTo(message);
    }

    @Then("the same secret is still shown")
    public void sameSecret() {
        assertThat(secretShown()).isEqualTo(secret);
    }

    @Then("the password sign-in method of {string} has a Second Factor, stored encrypted")
    public void hasSecondFactor(String email) {
        String stored = storedSecondFactor(email);
        assertThat(stored).as("stored Second Factor").isNotNull();
        // C-024: the secret is stored encrypted, never as it was shown
        assertThat(stored).startsWith("v1:").doesNotContain(secret);
    }

    @Then("the password sign-in method of {string} has no Second Factor")
    public void hasNoSecondFactor(String email) {
        assertThat(storedSecondFactor(email)).isNull();
    }

    @Then("the Security Audit Log records that {string} set up a Second Factor")
    public void auditRecordsSetUp(String email) {
        assertThat(jdbcClient.sql("""
                select count(*) from security_audit_log_entry
                where event_type = 'Second Factor Set Up'
                  and user_account_id = (select id from user_account where email = :email)
                  and occurred_at >= :since""").param("email", email).param("since", scenarioStart)
                .query(Integer.class).single()).isEqualTo(1);
    }

    private String secretShown() {
        return signIn.window().find(Span.class).id("second-factor-secret").getText().replace(" ", "");
    }

    private TextField codeField() {
        BrowserlessUIContext window = signIn.window();
        SetUpSecondFactorView view = window.find(SetUpSecondFactorView.class).single();
        return window.find(TextField.class, view).withCaption("Verificatiecode").single();
    }

    private void enter(String code) {
        BrowserlessUIContext window = signIn.window();
        window.test(codeField()).setValue(code);
        SetUpSecondFactorView view = window.find(SetUpSecondFactorView.class).single();
        window.test(window.find(Button.class, view).withText("Inschakelen").single()).click();
    }

    private java.util.List<String> paragraphsOfSetUp() {
        BrowserlessUIContext window = signIn.window();
        SetUpSecondFactorView view = window.find(SetUpSecondFactorView.class).single();
        return window.find(Paragraph.class, view).all().stream().map(Paragraph::getText).toList();
    }

    private String storedSecondFactor(String email) {
        return jdbcClient.sql("""
                select second_factor_credential from sign_in_method
                where method_type = 'Password' and user_account_id = (select id from user_account where email = :email)""")
                .param("email", email).query(String.class).optional().orElse(null);
    }
}
