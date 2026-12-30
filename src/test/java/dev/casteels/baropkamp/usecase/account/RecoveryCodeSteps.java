package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import dev.casteels.baropkamp.usecase.ActorSteps;
import io.cucumber.java.After;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.SimpleMailMessage;

/**
 * Steps of the Recovery Codes (UC-046 BR-004): the screen that shows a new set once, in every use case that makes
 * one (UC-010, UC-046, UC-048), and the sign-in with a Recovery Code (UC-011 A14, BR-011).
 */
public class RecoveryCodeSteps {

    private static final String NOTIFICATION_SUBJECT = "Herstelcode gebruikt bij Bar op Kamp";

    private final SignInSteps signIn;
    private final ActorSteps actor;
    private final JdbcClient jdbcClient;

    private List<String> shown = List.of();

    public RecoveryCodeSteps(SignInSteps signIn, ActorSteps actor, JdbcClient jdbcClient) {
        this.signIn = signIn;
        this.actor = actor;
        this.jdbcClient = jdbcClient;
    }

    @After
    public void restoreTestData() {
        // UC-011 A14: the Recovery Codes of Rik Herstel (R__uc011_sign_in.sql), of which only one is used
        jdbcClient.sql("""
                update recovery_code set used_at = case id when 900181
                    then timestamp with time zone '2026-03-10 10:00:00+01' end
                where id between 900180 and 900189""").update();
    }

    // --- the Recovery Codes shown once ---

    @Then("{int} Recovery Codes of {int} letters and digits are shown with the text {string}")
    public void codesShown(int count, int length, String text) {
        BrowserlessUIContext window = signIn.window();
        Div list = window.find(Div.class).id("recovery-codes");
        shown = window.find(Span.class, list).all().stream().map(Span::getText).toList();
        assertThat(shown).hasSize(count).allSatisfy(code -> assertThat(code).matches("[a-z0-9]{" + length + "}"));
        assertThat(shown).doesNotHaveDuplicates();
        assertThat(window.find(Paragraph.class).id("recovery-codes-instruction").getText()).isEqualTo(text);
    }

    @Then("the Recovery Codes are offered with the choices {string}, {string} and {string}")
    public void choicesOffered(String copy, String download, String saved) {
        Div panel = signIn.window().find(Div.class).id("recovery-codes-panel");
        assertThat(signIn.window().find(Button.class, panel).all().stream().map(Button::getText))
                .containsExactly(copy, download, saved);
    }

    @Then("the Recovery Codes are no longer shown")
    public void noLongerShown() {
        assertThat(signIn.window().find(Div.class).withId("recovery-codes-panel").exists()).isFalse();
    }

    @Then("{string} has {int} unused Recovery Codes, the ones shown, stored only as a one-way hash")
    public void storedAsHash(String email, int count) {
        List<String> stored = unusedHashes(email);
        assertThat(stored).hasSize(count);
        // UC-046 BR-004: never in a readable form
        assertThat(stored).doesNotContainAnyElementsOf(shown);
        assertThat(stored).containsExactlyInAnyOrderElementsOf(shown.stream().map(RecoveryCodeSteps::sha256).toList());
    }

    @Then("{string} has {int} unused Recovery Codes")
    public void unusedCodes(String email, int count) {
        assertThat(unusedHashes(email)).hasSize(count);
    }

    @Then("{string} has no Recovery Codes")
    public void noCodes(String email) {
        assertThat(jdbcClient.sql("""
                select count(*) from recovery_code r join sign_in_method m on m.id = r.sign_in_method_id
                join user_account u on u.id = m.user_account_id where u.email = :email""")
                .param("email", email).query(Integer.class).single()).isZero();
    }

    @Then("no code of the earlier set of {string} is kept")
    public void earlierSetVoided(String email) {
        assertThat(jdbcClient.sql("""
                select count(*) from recovery_code r join sign_in_method m on m.id = r.sign_in_method_id
                join user_account u on u.id = m.user_account_id
                where u.email = :email and r.id between 900000 and 999999""")
                .param("email", email).query(Integer.class).single()).isZero();
    }

    // --- UC-011 A14 ---

    @Then("the verification code is asked for with the choice {string}")
    public void codeWithChoice(String choice) {
        signIn.askedForCode();
        assertThat(signIn.window().find(Button.class).withText(choice).exists()).as(choice).isTrue();
    }

    @Then("a Recovery Code is asked for with the label {string}")
    public void recoveryCodeAsked(String label) {
        assertThat(signIn.window().find(TextField.class).withCaption(label).exists()).isTrue();
    }

    @When("the Staff User enters the Recovery Code {string}")
    public void enterRecoveryCode(String code) {
        BrowserlessUIContext window = signIn.window();
        window.test(window.find(TextField.class).withCaption("Herstelcode").single()).setValue(code);
        window.test(window.find(Button.class).withText("Aanmelden").single()).click();
    }

    @When("the Staff User signs in as {string} with the right password and the Recovery Code {string}")
    public void signInWithRecoveryCode(String email, String code) {
        signIn.enterRightPassword(email);
        signIn.choose("Herstelcode gebruiken");
        enterRecoveryCode(code);
    }

    @Then("the Recovery Code {string} of {string} is used")
    public void codeUsed(String code, String email) {
        assertThat(usedAt(code, email)).as("used").isTrue();
    }

    @Then("the Recovery Code {string} of {string} is still unused")
    public void codeUnused(String code, String email) {
        assertThat(usedAt(code, email)).as("used").isFalse();
    }

    @Then("the Recovery Code notification is sent to {string} with the subject {string} and the text {string}")
    public void notificationSent(String email, String subject, String text) {
        List<SimpleMailMessage> sent = actor.sentEmails().stream()
                .filter(each -> each.getTo()[0].equals(email) && subject.equals(each.getSubject())).toList();
        assertThat(sent).hasSize(1);
        assertThat(sent.getFirst().getText()).isEqualTo(text.replace("<moment>", signIn.signInMoment(email)));
    }

    @Then("no Recovery Code notification is sent")
    public void noNotification() {
        assertThat(actor.sentEmails()).noneMatch(sent -> NOTIFICATION_SUBJECT.equals(sent.getSubject()));
    }

    private boolean usedAt(String code, String email) {
        return jdbcClient.sql("""
                select r.used_at is not null from recovery_code r join sign_in_method m on m.id = r.sign_in_method_id
                join user_account u on u.id = m.user_account_id where u.email = :email and r.code_hash = :hash""")
                .param("email", email).param("hash", sha256(code)).query(Boolean.class).single();
    }

    private List<String> unusedHashes(String email) {
        return jdbcClient.sql("""
                select r.code_hash from recovery_code r join sign_in_method m on m.id = r.sign_in_method_id
                join user_account u on u.id = m.user_account_id where u.email = :email and r.used_at is null""")
                .param("email", email).query(String.class).list();
    }

    // the one-way hash of the entity model, of the code as it is entered ignoring case (UC-011 BR-011)
    private static String sha256(String code) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(code.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8)));
        }
        catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
