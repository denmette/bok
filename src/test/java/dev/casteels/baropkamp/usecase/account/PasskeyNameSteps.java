package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.TextField;
import io.cucumber.java.Before;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Steps of the name of a Passkey (UC-048 BR-007), when it is added (UC-010 step 4, UC-048 A5) and renamed
 * (UC-048 A18), in the window of {@link SignInSteps}.
 */
public class PasskeyNameSteps {

    // the choice that stores the name: completing the Invitation, adding a Passkey, renaming one
    private static final List<String> SAVE = List.of("Verder", "Passkey opslaan", "Naam opslaan");

    private final SignInSteps signIn;
    private final JdbcClient jdbcClient;

    private OffsetDateTime scenarioStart;

    public PasskeyNameSteps(SignInSteps signIn, JdbcClient jdbcClient) {
        this.signIn = signIn;
        this.jdbcClient = jdbcClient;
    }

    @Before
    public void startScenario() {
        scenarioStart = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).minusSeconds(1);
    }

    @When("the device registers a Passkey")
    public void deviceRegisters() {
        BrowserlessUIContext window = signIn.window();
        window.test(window.find(Button.class).withText("Een passkey gebruiken").single()).click();
    }

    @Then("the Passkey is suggested the name {string}")
    public void suggestedName(String name) {
        assertThat(nameField().getValue()).isEqualTo(name);
    }

    @When("the Staff User names the Passkey {string}")
    public void namePasskey(String name) {
        BrowserlessUIContext window = signIn.window();
        window.test(nameField()).setValue(name);
        window.test(window.find(Button.class).all().stream().filter(button -> SAVE.contains(button.getText()))
                .findFirst().orElseThrow()).click();
    }

    @When("the Staff User names the Passkey with {int} characters")
    public void namePasskeyOfLength(int length) {
        namePasskey("p".repeat(length));
    }

    @Then("the name of the Passkey is marked with the message {string}")
    public void nameMarked(String message) {
        TextField name = nameField();
        assertThat(name.isInvalid()).isTrue();
        assertThat(name.getErrorMessage()).isEqualTo(message);
    }

    @Then("the Passkey of {string} is named {string} and was last used at the completion")
    public void namedAndUsed(String email, String name) {
        assertThat(passkey(email, "passkey_label", String.class)).isEqualTo(name);
        // UC-010 step 7: the completion sets the moment the Passkey was last used, as UC-011 step 6
        assertThat(passkey(email, "passkey_last_used_at", OffsetDateTime.class)).isAfterOrEqualTo(scenarioStart);
    }

    @Then("the Passkey of {string} has a name of {int} characters")
    public void nameLength(String email, int length) {
        assertThat(passkey(email, "passkey_label", String.class)).hasSize(length);
    }

    private TextField nameField() {
        return signIn.window().find(TextField.class).id("passkey-name");
    }

    // the newest Passkey of the User Account
    private <T> T passkey(String email, String column, Class<T> type) {
        return jdbcClient.sql("select m." + column + """
                 from sign_in_method m
                join user_account u on u.id = m.user_account_id
                where u.email = :email and m.method_type = 'Passkey' order by m.created_at desc, m.id desc limit 1""")
                .param("email", email).query(type).single();
    }
}
