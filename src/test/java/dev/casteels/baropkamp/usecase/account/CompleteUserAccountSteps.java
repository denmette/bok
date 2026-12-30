package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import dev.casteels.baropkamp.account.ui.CompleteUserAccountView;
import dev.casteels.baropkamp.usecase.TestAuthenticator;
import dev.casteels.baropkamp.usecase.TestBrowser;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Steps of UC-010 Complete User Account: a Staff User who is not signed in opens the link of an Invitation, in
 * the window of {@link SignInSteps}, so that its steps check the screens after the completion.
 */
public class CompleteUserAccountSteps {

    // the tokens the Invitation links of the test data carry (R__uc010_complete_user_account.sql)
    private static final Map<String, String> TOKENS = Map.ofEntries(
            Map.entry("ivo.uitgenodigd@example.test", "uc010-ivo"),
            Map.entry("iris.uitgenodigd@example.test", "uc010-iris"),
            Map.entry("evi.verlopen@example.test", "uc010-evi"),
            Map.entry("uma.gebruikt@example.test", "uc010-uma"),
            Map.entry("dirk.uitgeschakeld@example.test", "uc010-dirk"),
            Map.entry("paula.primair@example.test", "uc010-paula"),
            Map.entry("nora.nogmaals@example.test", "uc010-nora"),
            Map.entry("wout.uitgenodigd@example.test", "uc010-wout"),
            Map.entry("fien.uitgenodigd@example.test", "uc010-fien"),
            Map.entry("greet.uitgenodigd@example.test", "uc010-greet"),
            Map.entry("helga.host@example.test", "uc010-helga"));
    private static final Pattern ARGON2ID =
            Pattern.compile("\\$argon2id\\$v=19\\$m=(\\d+),t=(\\d+),p=(\\d+)\\$[^$]+\\$[^$]+");
    private static final List<Long> INVITED = List.of(900150L, 900151L, 900152L, 900153L, 900157L, 900159L, 900160L, 900161L,
            900163L, 900164L);

    private final SignInSteps signIn;
    private final JdbcClient jdbcClient;
    private final TestBrowser browser;

    private OffsetDateTime scenarioStart;
    // the exact start, so that the audit entries of the scenario before, in the same second, do not count
    private OffsetDateTime auditStart;
    private String secret;

    public CompleteUserAccountSteps(SignInSteps signIn, JdbcClient jdbcClient, TestBrowser browser) {
        this.signIn = signIn;
        this.jdbcClient = jdbcClient;
        this.browser = browser;
    }

    @Before
    public void startScenario() {
        scenarioStart = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).minusSeconds(1);
        auditStart = OffsetDateTime.now();
        restoreTestData();
    }

    @After
    public void restoreTestData() {
        jdbcClient.sql("delete from sign_in_method where user_account_id in (:ids)").param("ids", INVITED).update();
        jdbcClient.sql("delete from known_device where user_account_id in (:ids)").param("ids", INVITED).update();
        jdbcClient.sql("delete from activity_role where user_account_id in (:ids)").param("ids", INVITED).update();
        // UC-049 BR-004: the copies of the open Platform-Level Notifications a new Platform Host received
        jdbcClient.sql("delete from notification where recipient_id in (:ids)").param("ids", INVITED).update();
        jdbcClient.sql("delete from invitation where user_account_id in (:ids) and id < 900000")
                .param("ids", INVITED).update();
        jdbcClient.sql("""
                update user_account set status = 'Invited', completed_at = null, last_sign_in_at = null,
                    last_selected_activity_id = null, passkey_user_handle = null
                where id in (:ids)""").param("ids", INVITED).update();
        jdbcClient.sql("""
                update invitation set handover_at = now() - interval '1 day', expires_at = now() + interval '13 days',
                    used_at = null, invalidated_at = null
                where id in (900150, 900151, 900154, 900156, 900157, 900159, 900160, 900161, 900163, 900164)""").update();
        jdbcClient.sql("""
                update invitation set handover_at = now() - interval '15 days', expires_at = now() - interval '1 day'
                where id = 900152""").update();
        jdbcClient.sql("""
                insert into activity_role (id, activity_id, user_account_id, role, granted_at)
                values (900350, 900207, 900158, 'Primary Supervisor', timestamp with time zone '2026-03-03 10:00:00+01')
                on conflict (id) do update set role = 'Primary Supervisor'""").update();
        jdbcClient.sql("delete from activity_role where user_account_id = 900158 and id <> 900350").update();
        jdbcClient.sql("""
                insert into activity_role (id, activity_id, user_account_id, role, granted_at)
                values (900351, 900210, 900162, 'Primary Supervisor', timestamp with time zone '2026-03-03 10:00:00+01')
                on conflict (id) do update set role = 'Primary Supervisor'""").update();
        jdbcClient.sql("delete from activity_role where user_account_id = 900162 and id <> 900351").update();
        jdbcClient.sql("update notification set handled_at = null, outcome = null where id = 900561").update();
        jdbcClient.sql("""
                insert into pending_assignment (id, activity_id, email, role, former_primary_keeps_member, created_at,
                                                created_by_id)
                values (900450, 900208, 'ivo.uitgenodigd@example.test', 'Member', null,
                        timestamp with time zone '2026-12-01 10:00:00+01', 900001),
                       (900451, 900207, 'paula.primair@example.test', 'Primary Supervisor', true,
                        timestamp with time zone '2026-12-01 10:00:00+01', 900001),
                       (900452, 900208, 'nora.nogmaals@example.test', 'Member', null,
                        timestamp with time zone '2026-12-01 10:00:00+01', 900001),
                       (900453, 900208, 'wout.uitgenodigd@example.test', 'Member', null,
                        timestamp with time zone '2026-12-01 10:00:00+01', 900001),
                       (900454, 900209, 'wout.uitgenodigd@example.test', 'Member', null,
                        timestamp with time zone '2026-12-01 10:00:00+01', 900001),
                       (900455, 900210, 'fien.uitgenodigd@example.test', 'Primary Supervisor', false,
                        timestamp with time zone '2026-12-01 10:00:00+01', 900001),
                       (900456, 900211, 'greet.uitgenodigd@example.test', 'Primary Supervisor', null,
                        timestamp with time zone '2026-12-01 10:00:00+01', 900001)
                on conflict do nothing""").update();
    }

    // --- preconditions of the test data ---

    @Given("{string} has a valid Invitation")
    public void hasValidInvitation(String email) {
        assertThat(jdbcClient.sql("""
                select count(*) from invitation i join user_account u on u.id = i.user_account_id
                where u.email = :email and u.status = 'Invited' and i.used_at is null and i.invalidated_at is null
                  and i.expires_at > now()""").param("email", email).query(Integer.class).single()).isEqualTo(1);
    }

    @Given("{string} has a Pending Assignment as {string} in {string}")
    public void hasPendingAssignment(String email, String role, String activity) {
        assertThat(pendingRoles(email, activity)).containsExactly(role);
    }

    @Given("the Invitation of {string} reached its expiry moment")
    public void invitationExpired(String email) {
        assertThat(jdbcClient.sql("""
                select count(*) from invitation i join user_account u on u.id = i.user_account_id
                where u.email = :email and i.used_at is null and i.invalidated_at is null and i.expires_at <= now()""")
                .param("email", email).query(Integer.class).single()).isEqualTo(1);
    }

    @Given("the Invitation of {string} was used before")
    public void invitationIsUsed(String email) {
        assertThat(invitationUsedAt(TOKENS.get(email))).isNotNull();
    }

    @Given("{string} was sent a newer Invitation")
    public void wasSentNewerInvitation(String email) {
        assertThat(jdbcClient.sql("""
                select count(*) from invitation i join user_account u on u.id = i.user_account_id
                where u.email = :email and i.invalidated_at is not null""").param("email", email)
                .query(Integer.class).single()).isEqualTo(1);
        hasValidInvitation(email);
    }

    @Given("the User Account of {string} is disabled")
    public void accountIsDisabled(String email) {
        assertThat(status(email)).isEqualTo("Disabled");
    }

    @Given("the expiry moment of the Invitation of {string} is one minute from now")
    public void expiresInOneMinute(String email) {
        setExpiry(email, OffsetDateTime.now().plusMinutes(1));
    }

    @Given("the expiry moment of the Invitation of {string} is reached just now")
    public void expiresNow(String email) {
        // the clock of the application, not of the database
        setExpiry(email, OffsetDateTime.now());
    }

    // --- the Staff User ---

    @When("the Staff User opens the link of the Invitation of {string}")
    public void openInvitation(String email) {
        open(TOKENS.get(email));
    }

    @When("the Staff User opens the link of the earlier Invitation of {string}")
    public void openEarlierInvitation(String email) {
        open("uc010-vera-earlier");
    }

    @When("the Staff User opens the link of the newer Invitation of {string}")
    public void openNewerInvitation(String email) {
        open("uc010-vera-newer");
    }

    @When("the Staff User opens an Invitation link that matches no Invitation")
    public void openUnknownInvitation() {
        open("uc010-" + UUID.randomUUID());
    }

    @When("the Staff User chooses the password {string}")
    public void choosePassword(String password) {
        BrowserlessUIContext window = signIn.window();
        window.test(window.find(PasswordField.class, view()).single()).setValue(password);
        window.test(window.find(Button.class, view()).withText("Verder").single()).click();
    }

    @When("the Staff User sets up the Second Factor with the verification code of the secret shown")
    public void setUpSecondFactor() {
        secret = secretShown();
        enterCode(SignInSteps.code(secret, 0));
    }

    @When("the Staff User enters a wrong verification code in the setup of the Second Factor")
    public void enterWrongCode() {
        secret = secretShown();
        enterCode(SignInSteps.code(secret, 20));
    }

    @When("the Staff User chooses {string} instead of setting up the Second Factor")
    public void chooseInsteadOfSetUp(String choice) {
        BrowserlessUIContext window = signIn.window();
        window.test(window.find(Button.class, view()).withText(choice).single()).click();
    }

    @When("the Staff User registers a Passkey on the device")
    public void registerPasskey() {
        BrowserlessUIContext window = signIn.window();
        window.test(window.find(Button.class, view()).withText("Een passkey gebruiken").single()).click();
        // UC-010 step 4: the Staff User keeps the name suggested for the Passkey
        if (window.find(TextField.class).withId("passkey-name").exists()) {
            window.test(window.find(Button.class, view()).withText("Verder").single()).click();
        }
    }

    @When("the Staff User does not complete the registration of the Passkey on the device")
    public void doesNotCompletePasskey() {
        browser.authenticator().behave(TestAuthenticator.Behaviour.CANCEL);
        registerPasskey();
    }

    @When("a newer Invitation is sent to {string} while the Staff User registers a Passkey on the device")
    public void newerInvitationWhileRegistering(String email) {
        browser.authenticator().whileRegistering(() -> newerInvitationSent(email));
        registerPasskey();
    }

    @When("{string} completes the User Account with the password {string} and {string}")
    public void completeWithoutSecondFactor(String email, String password, String choice) {
        openInvitation(email);
        choosePassword(password);
        chooseInsteadOfSetUp(choice);
    }

    @When("a newer Invitation is sent to {string} meanwhile")
    public void newerInvitationSent(String email) {
        // a competing change: the new Invitation makes the earlier link invalid (UC-043 BR-002)
        long accountId = accountId(email);
        jdbcClient.sql("update invitation set invalidated_at = now() where user_account_id = :id and used_at is null")
                .param("id", accountId).update();
        jdbcClient.sql("""
                insert into invitation (user_account_id, token_hash, handover_at, expires_at)
                values (:id, :hash, now(), now() + interval '14 days')""")
                .param("id", accountId).param("hash", UUID.randomUUID().toString()).update();
    }

    // --- outcomes on the screen ---

    @Then("the name {string} and the email address {string} are shown")
    public void nameAndEmailShown(String name, String email) {
        BrowserlessUIContext window = signIn.window();
        assertThat(window.find(Paragraph.class).id("invitation-name").getText()).isEqualTo(name);
        assertThat(window.find(Paragraph.class).id("invitation-email").getText()).isEqualTo(email);
    }

    @Then("no name or email address is shown")
    public void noNameOrEmail() {
        BrowserlessUIContext window = signIn.window();
        assertThat(window.find(Paragraph.class).withId("invitation-name").exists()).isFalse();
        assertThat(window.find(Paragraph.class).withId("invitation-email").exists()).isFalse();
        assertThat(window.find(PasswordField.class).exists()).as("no sign-in method offered").isFalse();
    }

    @Then("the Invitation is refused with the message {string}")
    public void invitationRefused(String message) {
        BrowserlessUIContext window = signIn.window();
        assertThat(window.find(CompleteUserAccountView.class).exists()).isTrue();
        assertThat(window.find(Paragraph.class).id("invitation-result").getText()).isEqualTo(message);
        assertThat(window.find(PasswordField.class).exists()).as("no sign-in method offered").isFalse();
    }

    @Then("the Invitation shows the message {string}, and the sign-in methods are offered again")
    public void invitationShowsMessage(String message) {
        BrowserlessUIContext window = signIn.window();
        assertThat(window.find(Notification.class).all().stream().map(n -> window.test(n).getText()))
                .contains(message);
        assertThat(window.find(Button.class, view()).withText("Een passkey gebruiken").exists()).isTrue();
        assertThat(window.find(PasswordField.class, view()).exists()).isTrue();
    }

    @Then("the password is marked with the message {string}")
    public void passwordMarked(String message) {
        BrowserlessUIContext window = signIn.window();
        PasswordField password = window.find(PasswordField.class, view()).single();
        assertThat(password.isInvalid()).isTrue();
        assertThat(password.getErrorMessage()).isEqualTo(message);
        assertThat(window.find(Span.class).withId("second-factor-secret").exists()).isFalse();
    }

    @Then("the password shows the hint {string}")
    public void passwordShowsHint(String hint) {
        assertThat(signIn.window().find(PasswordField.class, view()).single().getHelperText()).isEqualTo(hint);
    }

    @Then("the setup of a Second Factor is offered, with the choice {string}")
    public void setUpOffered(String choice) {
        BrowserlessUIContext window = signIn.window();
        assertThat(secretShown()).matches("[A-Z2-7]{32}");
        assertThat(window.find(Button.class, view()).withText(choice).exists()).isTrue();
    }

    @Then("the setup of a Second Factor is offered, without the choice {string}")
    public void setUpOfferedWithout(String choice) {
        BrowserlessUIContext window = signIn.window();
        assertThat(secretShown()).matches("[A-Z2-7]{32}");
        assertThat(window.find(Button.class, view()).withText(choice).exists()).isFalse();
    }

    @Then("the verification code in the setup is marked with the message {string}")
    public void codeMarked(String message) {
        TextField code = codeField();
        assertThat(code.isInvalid()).isTrue();
        assertThat(code.getErrorMessage()).isEqualTo(message);
    }

    @Then("the same secret is still shown in the setup")
    public void sameSecret() {
        assertThat(secretShown()).isEqualTo(secret);
    }

    @Then("the confirmation {string} is not shown")
    public void confirmationNotShown(String text) {
        assertThat(signIn.window().find(Notification.class).all().stream()
                .map(notification -> signIn.window().test(notification).getText())).doesNotContain(text);
    }

    // --- outcomes in the data ---

    @Then("the User Account of {string} is active, with the moment its Invitation was completed")
    public void accountIsActive(String email) {
        assertThat(status(email)).isEqualTo("Active");
        assertThat(jdbcClient.sql("select completed_at from user_account where email = :email").param("email", email)
                .query(OffsetDateTime.class).single()).isAfterOrEqualTo(scenarioStart);
    }

    @Then("the Invitation of {string} is used")
    public void invitationUsed(String email) {
        assertThat(invitationUsedAt(TOKENS.get(email))).isAfterOrEqualTo(scenarioStart);
    }

    @Then("the Invitation of {string} is still unused")
    public void invitationStillUnused(String email) {
        assertThat(invitationUsedAt(TOKENS.get(email))).isNull();
    }

    @Then("the earlier Invitation of {string} is still unused")
    public void earlierInvitationStillUnused(String email) {
        invitationStillUnused(email);
    }

    @Then("the password of {string} is stored only as an Argon2id hash with at least {int} KiB memory, {int} iterations and {int} lane(s)")
    public void passwordStoredAsHash(String email, int memory, int iterations, int lanes) {
        // NFR-012: only an Argon2id hash, never the password itself; the parameters from its PHC string
        String hash = passwordMethod(email, "credential");
        Matcher phc = ARGON2ID.matcher(hash);
        assertThat(phc.matches()).as("Argon2id PHC string: %s", hash).isTrue();
        assertThat(Integer.parseInt(phc.group(1))).as("memory in KiB").isGreaterThanOrEqualTo(memory);
        assertThat(Integer.parseInt(phc.group(2))).as("iterations").isGreaterThanOrEqualTo(iterations);
        assertThat(Integer.parseInt(phc.group(3))).as("lanes").isGreaterThanOrEqualTo(lanes);
        assertThat(hash).doesNotContain("Kampvuur");
    }

    @Then("the Second Factor of {string} is stored encrypted, never as it was shown")
    public void secondFactorEncrypted(String email) {
        // C-024: the secret is stored encrypted, never as it was shown
        assertThat(passwordMethod(email, "second_factor_credential")).startsWith("v1:").doesNotContain(secret);
    }

    @Then("the only sign-in method of {string} is the Passkey registered on the device")
    public void onlyPasskey(String email) {
        TestAuthenticator device = browser.authenticator();
        Map<String, Object> method = jdbcClient.sql("""
                select method_type, credential, passkey_credential_id, passkey_signature_count,
                       passkey_user_verified, passkey_backup_eligible, passkey_backed_up, enabled
                from sign_in_method where user_account_id = :id""").param("id", accountId(email)).query().singleRow();
        assertThat(method).containsEntry("method_type", "Passkey")
                .containsEntry("credential", device.publicKey())
                .containsEntry("passkey_credential_id", device.credentialId())
                .containsEntry("passkey_signature_count", 0L)
                .containsEntry("passkey_user_verified", true)
                .containsEntry("passkey_backup_eligible", false)
                .containsEntry("passkey_backed_up", false)
                .containsEntry("enabled", true);
    }

    @Then("the User Account of {string} keeps the random user handle the device knows it by")
    public void keepsUserHandle(String email) {
        String handle = jdbcClient.sql("select passkey_user_handle from user_account where email = :email")
                .param("email", email).query(String.class).single();
        // entity model: 64 random bytes, base64url, never the id or the email address
        assertThat(handle).isEqualTo(browser.authenticator().userHandle()).hasSize(86);
        assertThat(java.util.Base64.getUrlDecoder().decode(handle)).hasSize(64);
    }

    @Then("no user handle for a Passkey is stored for {string}")
    public void noUserHandle(String email) {
        assertThat(jdbcClient.sql("""
                select count(*) from user_account where email = :email and passkey_user_handle is null""")
                .param("email", email).query(Integer.class).single()).isEqualTo(1);
    }

    @Then("{string} has no sign-in method")
    public void noSignInMethod(String email) {
        assertThat(jdbcClient.sql("select count(*) from sign_in_method where user_account_id = :id")
                .param("id", accountId(email)).query(Integer.class).single()).isZero();
    }

    @Then("no Second Factor Set Up is recorded for {string}")
    public void noSecondFactorSetUp(String email) {
        assertThat(auditEntries(email, "and event_type = 'Second Factor Set Up'")).isZero();
    }

    @Then("nothing is recorded in the Security Audit Log for {string}")
    public void nothingRecorded(String email) {
        assertThat(auditEntries(email, "")).isZero();
    }

    @Then("{string} still has a Pending Assignment as {string} in {string}")
    public void stillHasPendingAssignment(String email, String role, String activity) {
        hasPendingAssignment(email, role, activity);
    }

    @Then("this browser is known to {string}")
    public void browserIsKnown(String email) {
        // UC-011 BR-006: the browser keeps the identifier, and the device is known to the User Account
        assertThat(browser.deviceIdentifier()).isPresent();
        assertThat(jdbcClient.sql("select max(last_seen_at) from known_device where user_account_id = :id")
                .param("id", accountId(email)).query(OffsetDateTime.class).single()).isAfterOrEqualTo(scenarioStart);
    }

    // --- helpers ---

    private void open(String token) {
        signIn.openWindow().getUI().navigate(CompleteUserAccountView.class, token);
    }

    private CompleteUserAccountView view() {
        return signIn.window().find(CompleteUserAccountView.class).single();
    }

    private TextField codeField() {
        return signIn.window().find(TextField.class, view()).withCaption("Verificatiecode").single();
    }

    private void enterCode(String code) {
        BrowserlessUIContext window = signIn.window();
        window.test(codeField()).setValue(code);
        window.test(window.find(Button.class, view()).withText("Inschakelen").single()).click();
    }

    private String secretShown() {
        return signIn.window().find(Span.class).id("second-factor-secret").getText().replace(" ", "");
    }

    private void setExpiry(String email, OffsetDateTime expiresAt) {
        jdbcClient.sql("""
                update invitation set expires_at = :expiresAt, handover_at = :handoverAt
                where id = (select i.id from invitation i join user_account u on u.id = i.user_account_id
                            where u.email = :email and i.used_at is null and i.invalidated_at is null)""")
                .param("expiresAt", expiresAt).param("handoverAt", expiresAt.minusDays(14)).param("email", email)
                .update();
    }

    private OffsetDateTime invitationUsedAt(String token) {
        return jdbcClient.sql("""
                select used_at from invitation where token_hash = encode(sha256(convert_to(:token, 'UTF8')), 'hex')""")
                .param("token", token).query(OffsetDateTime.class).list().getFirst();
    }

    private List<String> pendingRoles(String email, String activity) {
        return jdbcClient.sql("""
                select p.role from pending_assignment p join activity a on a.id = p.activity_id
                where lower(p.email) = lower(:email) and a.name = :activity""")
                .param("email", email).param("activity", activity).query(String.class).list();
    }

    private String status(String email) {
        return jdbcClient.sql("select status from user_account where email = :email").param("email", email)
                .query(String.class).single();
    }

    private long accountId(String email) {
        return jdbcClient.sql("select id from user_account where email = :email").param("email", email)
                .query(Long.class).single();
    }

    private String passwordMethod(String email, String column) {
        return jdbcClient.sql("select " + column + " from sign_in_method where method_type = 'Password'"
                + " and user_account_id = :id").param("id", accountId(email)).query(String.class).single();
    }

    private int auditEntries(String email, String condition) {
        return jdbcClient.sql("select count(*) from security_audit_log_entry where user_account_id = :id"
                + " and occurred_at >= :since " + condition)
                .param("id", accountId(email)).param("since", auditStart).query(Integer.class).single();
    }
}
