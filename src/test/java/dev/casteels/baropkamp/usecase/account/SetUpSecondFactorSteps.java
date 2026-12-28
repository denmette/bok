package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.Decoder;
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
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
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

    @Then("the code to scan holds the secret shown as a standard time-based key with periods of 30 seconds")
    public void codeToScanHoldsStandardKey() throws Exception {
        BrowserlessUIContext window = signIn.window();
        String src = window.find(Image.class).id("second-factor-qr-code").getSrc();
        String svg = new String(Base64.getDecoder().decode(src.substring(src.indexOf(',') + 1)),
                StandardCharsets.UTF_8);
        URI key = URI.create(new Decoder().decode(modules(svg)).getText());
        Map<String, String> parameters = Arrays.stream(key.getRawQuery().split("&"))
                .map(parameter -> parameter.split("=", 2))
                .collect(Collectors.toMap(pair -> pair[0],
                        pair -> URLDecoder.decode(pair[1], StandardCharsets.UTF_8)));
        // UC-046 BR-003: the common key format of time-based codes, read by every authenticator app
        assertThat(key.getScheme()).isEqualTo("otpauth");
        assertThat(key.getHost()).isEqualTo("totp");
        assertThat(parameters.get("secret")).isEqualTo(secretShown());
        // UC-046 BR-001: periods of 30 seconds; missing values mean the standard's defaults
        assertThat(parameters.getOrDefault("period", "30")).isEqualTo("30");
        assertThat(parameters.getOrDefault("digits", "6")).isEqualTo("6");
        assertThat(parameters.getOrDefault("algorithm", "SHA1")).isEqualTo("SHA1");
    }

    /** Reads the dark modules of the code to scan back from the squares of its SVG path. */
    private static BitMatrix modules(String svg) {
        Matcher box = Pattern.compile("viewBox=\"0 0 (\\d+) (\\d+)\"").matcher(svg);
        assertThat(box.find()).isTrue();
        int width = Integer.parseInt(box.group(1));
        Matcher square = Pattern.compile("M(\\d+) (\\d+)h1v1h-1z").matcher(svg);
        BitMatrix all = new BitMatrix(width, Integer.parseInt(box.group(2)));
        int left = width;
        int top = width;
        int right = 0;
        int bottom = 0;
        while (square.find()) {
            int x = Integer.parseInt(square.group(1));
            int y = Integer.parseInt(square.group(2));
            all.set(x, y);
            left = Math.min(left, x);
            top = Math.min(top, y);
            right = Math.max(right, x);
            bottom = Math.max(bottom, y);
        }
        // the finder patterns sit in three corners, so the dark modules span the whole code
        int size = right - left + 1;
        assertThat(bottom - top + 1).isEqualTo(size);
        BitMatrix code = new BitMatrix(size);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (all.get(left + x, top + y)) {
                    code.set(x, y);
                }
            }
        }
        return code;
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
