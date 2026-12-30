package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.browserless.SecuredBrowserlessApplicationContext;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasText;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.RouterLink;
import dev.casteels.baropkamp.account.ui.ChooseActivityView;
import dev.casteels.baropkamp.account.ui.CreateUserAccountView;
import dev.casteels.baropkamp.account.ui.DashboardView;
import dev.casteels.baropkamp.account.ui.SecondFactorReminderView;
import dev.casteels.baropkamp.account.ui.SetUpSecondFactorView;
import dev.casteels.baropkamp.account.ui.SignInView;
import dev.casteels.baropkamp.usecase.ActorSteps;
import dev.casteels.baropkamp.usecase.TestAuthenticator;
import dev.casteels.baropkamp.usecase.TestBrowser;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.mockito.Mockito;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.security.core.Authentication;

/**
 * Steps of UC-011 Sign In: a Staff User signs in with a password and a second factor in the window of a browser
 * that is not signed in yet.
 */
public class SignInSteps {

    // the test password and second factor secret of every test User Account (R__uc011_sign_in.sql)
    private static final String TEST_PASSWORD = "Kampvuur-2027!";
    private static final String SECOND_FACTOR_SECRET = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ";
    // UC-011 BR-007, BR-008: the moment as in the Invitation (UC-009 BR-003)
    private static final DateTimeFormatter MOMENT = DateTimeFormatter
            .ofPattern("d MMMM yyyy 'om' HH:mm:ss '(Europe/Brussels)'", Locale.of("nl"));
    private static final ZoneId BRUSSELS = ZoneId.of("Europe/Brussels");
    private static final String SIGN_IN_NOTIFICATION_SUBJECT = "Nieuwe aanmelding bij Bar op Kamp";
    private static final String BLOCK_REPORT_SUBJECT = "Aanmelden geblokkeerd";
    private static final String BLOCK_REPORT_START = "Aanmelden met wachtwoord voor het account van ";

    // the Passkeys of the test data (R__uc011_sign_in.sql): identifier, private key of the device, user handle
    private static final Map<String, List<String>> PASSKEYS = Map.of(
            "pia.passkey@example.test", List.of("ZJVnsLni0DOLrsQML2rfLQ",
                    "MIGHAgEAMBMGByqGSM49AgEGCCqGSM49AwEHBG0wawIBAQQg8Q35STWS81-eWWpLKtpVhyS8WIUP7_I3dUCrsMjc0fuhRANCAATXdQr65BbXzu0mVET0JD_W3lr34Hvxg68ke9OKlZN76AmafliJiTp3T7yAECwOpBLactAhmOTjTlcEPmnP1l6Q",
                    "wiPmllCdBv8evnvoA214TdTAMHhs2IJmKs3Fcy33pKp-g8x7cua8zMI_d4N-t1aEAI45l8XaFq7NaJ5vrANscg"),
            "dora.disabled@example.test", List.of("FQyfdzXfFCneMo1SxTWWfw",
                    "MIGHAgEAMBMGByqGSM49AgEGCCqGSM49AwEHBG0wawIBAQQg3kQ3IpeH_91qgidEGvuIdlWvdn4XJOsV6ZTjCnZQvlWhRANCAAT9g9fcRv4b0Zpgjrjq0V3baBlY7rUeIUBTZQNVSiorQX0b6ZoqO7ykKqWXt6KkXO0JwZ_ZszctNCiJ9RFQDZZ7",
                    "pY-7b2XWeHnJOX_ZxtBoeeDp_SRxcNE50CbraMX8UmJSePwbQIr4uMWaqM8o5HfQq9yLe6tWVZJgnoMpPAMBlA"));

    private final SecuredBrowserlessApplicationContext<Authentication> app;
    private final ActorSteps actor;
    private final JdbcClient jdbcClient;
    private final TestBrowser browser;

    private final List<BrowserlessUIContext> windows = new ArrayList<>();
    private final Set<String> enteredAddresses = new LinkedHashSet<>();
    private BrowserlessUIContext window;
    private OffsetDateTime scenarioStart;
    // the exact start, so that the audit entries of the scenario before, in the same second, do not count
    private OffsetDateTime auditStart;
    private final List<Map<String, Object>> removedRoles = new ArrayList<>();
    private String lastFailedAddress;
    // the email address the sign-in with a Passkey enters first (UC-011 step 2)
    private String passkeyHolder = "niemand@example.test";
    private OffsetDateTime blockEnd;
    private int expectedBlockReports;
    private List<List<Long>> answerTimes;

    private final ThreadPoolTaskExecutor taskExecutor;

    public SignInSteps(SecuredBrowserlessApplicationContext<Authentication> app, ActorSteps actor,
            JdbcClient jdbcClient, TestBrowser browser, ThreadPoolTaskExecutor taskExecutor) {
        this.taskExecutor = taskExecutor;
        this.app = app;
        this.actor = actor;
        this.jdbcClient = jdbcClient;
        this.browser = browser;
    }

    @Before
    public void startScenario() {
        // work a former scenario left running, such as a block report, must not land in this one
        waitUntilIdle();
        scenarioStart = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).minusSeconds(1);
        auditStart = OffsetDateTime.now();
        browser.reset();
    }

    @After
    public void cleanUp() {
        waitForBlockReports();
        windows.forEach(each -> each.getUser().close());
        Set<String> addresses = new LinkedHashSet<>();
        enteredAddresses.forEach(address -> addresses.add(address.strip().toLowerCase(Locale.ROOT)));
        if (!addresses.isEmpty()) {
            jdbcClient.sql("delete from password_sign_in_failure where email_address in (:addresses)")
                    .param("addresses", addresses).update();
            jdbcClient.sql("delete from password_sign_in_block where email_address in (:addresses)")
                    .param("addresses", addresses).update();
            List<Long> accounts = jdbcClient.sql("select id from user_account where lower(email) in (:addresses)")
                    .param("addresses", addresses).query(Long.class).list();
            if (!accounts.isEmpty()) {
                jdbcClient.sql("delete from known_device where user_account_id in (:accounts)")
                        .param("accounts", accounts).update();
                jdbcClient.sql("""
                        update user_account
                        set last_selected_activity_id = case id when 900106 then 900202 end, last_sign_in_at = null
                        where id in (:accounts)""").param("accounts", accounts).update();
            }
        }
        jdbcClient.sql("delete from notification where message like :start and created_at >= :since")
                .param("start", BLOCK_REPORT_START + "%").param("since", scenarioStart).update();
        restoreAssignments();
        removedRoles.forEach(role -> jdbcClient.sql("""
                insert into activity_role (id, activity_id, user_account_id, role, granted_at)
                values (:id, :activity_id, :user_account_id, :role, :granted_at) on conflict do nothing""")
                .params(role).update());
        removedRoles.clear();
        // UC-011 steps 3-4: the Passkeys of the test data keep their signature counter of the test data
        jdbcClient.sql("""
                update sign_in_method set passkey_signature_count = 0, passkey_backed_up = false, passkey_last_used_at = null
                where id in (900141, 900142)""").update();
        // UC-046: the test User Accounts without Second Factor stay without one
        jdbcClient.sql("""
                update sign_in_method set second_factor_credential = null where id in (900120, 900121, 900122, 900133)""")
                .update();
        jdbcClient.sql("delete from recovery_code where sign_in_method_id in (900120, 900121, 900122, 900133)")
                .update();
    }

    /** Puts the roles, Pending Assignments and notifications of the test data back after a sign-in claimed them. */
    private void restoreAssignments() {
        jdbcClient.sql("""
                delete from activity_role
                where id < 900000 and user_account_id in (900105, 900108, 900110, 900112)""").update();
        jdbcClient.sql("update activity_role set role = 'Primary Supervisor' where id = 900307").update();
        jdbcClient.sql("""
                insert into activity_role (id, activity_id, user_account_id, role, granted_at)
                values (900308, 900206, 900111, 'Primary Supervisor', timestamp with time zone '2026-03-03 10:00:00+01')
                on conflict do nothing""").update();
        jdbcClient.sql("""
                insert into pending_assignment (id, activity_id, email, role, former_primary_keeps_member, created_at,
                                                created_by_id)
                values (900401, 900202, 'Pim.Pending@example.test', 'Member', null,
                        timestamp with time zone '2026-03-04 10:00:00+01', 900102),
                       (900402, 900204, 'bo.baas@example.test', 'Primary Supervisor', true,
                        timestamp with time zone '2026-03-04 10:00:00+01', 900001),
                       (900403, 900205, 'hanne.herfst@example.test', 'Primary Supervisor', null,
                        timestamp with time zone '2026-03-04 10:00:00+01', 900001),
                       (900404, 900206, 'kim.kerst@example.test', 'Primary Supervisor', false,
                        timestamp with time zone '2026-03-04 10:00:00+01', 900001)
                on conflict do nothing""").update();
        jdbcClient.sql("update notification set handled_at = null, outcome = null where id = 900501").update();
        jdbcClient.sql("update notification set hidden_at = null where id = 900502").update();
    }

    // --- the browser ---

    @Given("the Staff User uses a browser that reports {string}")
    public void browserReports(String userAgent) {
        browser.reportAs(userAgent);
    }

    @Given("the Staff User uses another browser")
    public void anotherBrowser() {
        browser.forgetDeviceIdentifier();
    }

    @Given("{string} has signed in from this browser before")
    public void hasSignedInBefore(String email) {
        signInWithRightPassword(email);
        assertThat(window.find(SignInView.class).exists()).as("signed in").isFalse();
        Mockito.reset(actor.emailService());
    }

    @Given("the last sign-in of {string} from this browser was {int} days ago")
    public void lastSignInFromThisBrowser(String email, int days) {
        OffsetDateTime then = OffsetDateTime.now().minusDays(days);
        jdbcClient.sql("""
                update known_device set first_seen_at = :then, last_seen_at = :then
                where user_account_id = (select id from user_account where email = :email)""")
                .param("then", then).param("email", email).update();
    }

    @Given("{string} no longer holds a role in {string}")
    public void noLongerHoldsRole(String email, String activity) {
        removedRoles.addAll(jdbcClient.sql("""
                select r.id, r.activity_id, r.user_account_id, r.role, r.granted_at
                from activity_role r join user_account u on u.id = r.user_account_id
                join activity a on a.id = r.activity_id where u.email = :email and a.name = :activity""")
                .param("email", email).param("activity", activity).query().listOfRows());
        jdbcClient.sql("""
                delete from activity_role r using user_account u, activity a
                where u.id = r.user_account_id and a.id = r.activity_id and u.email = :email and a.name = :activity""")
                .param("email", email).param("activity", activity).update();
    }

    @Given("password sign-in for {string} has failed {int} times from another browser")
    public void hasFailedElsewhere(String email, int times) {
        BrowserlessUIContext signedIn = window;
        hasFailed(email, times);
        window = signedIn;
        window.activate();
    }

    @When("password sign-in for {string} becomes blocked from another browser")
    public void becomesBlockedElsewhere(String email) {
        BrowserlessUIContext codeStep = window;
        isBlocked(email);
        window = codeStep;
        window.activate();
    }

    @When("the Email Service accepts emails again")
    public void emailServiceAcceptsAgain() {
        Mockito.reset(actor.emailService());
    }

    // --- signing in ---

    @When("a visitor who is not signed in opens the operational application")
    public void visitorOpensApplication() {
        openWindow().getUI().navigate("app");
    }

    @When("the Staff User signs in as {string} with the right password and second factor")
    public void signInWithRightPassword(String email) {
        signIn(email, TEST_PASSWORD, secondFactor(0));
    }

    @When("the Staff User signs in as {string} with the right password")
    public void signInWithRightPasswordOnly(String email) {
        signInWithPasswordOnly(email, TEST_PASSWORD);
    }

    @When("the Staff User enters the email address {string} and the right password")
    public void enterRightPassword(String email) {
        signInWithPasswordOnly(email, TEST_PASSWORD);
    }

    @When("the Staff User enters the email address {string} and a wrong password")
    public void enterWrongPassword(String email) {
        signInWithPasswordOnly(email, "Verkeerd-2027!");
    }

    @When("the Staff User enters the right verification code")
    public void enterRightCode() {
        enterCode(secondFactor(0));
    }

    @When("the Staff User enters a wrong verification code")
    public void enterWrongCode() {
        enterCode(secondFactor(20));
    }

    @When("the Staff User chooses {string} on the reminder")
    public void chooseOnReminder(String choice) {
        SecondFactorReminderView view = window.find(SecondFactorReminderView.class).single();
        window.test(window.find(Button.class, view).withText(choice).single()).click();
    }

    @When("the Staff User signs in as {string} with a wrong password")
    public void signInWithWrongPassword(String email) {
        signIn(email, "Verkeerd-2027!", secondFactor(0));
    }

    @When("the Staff User signs in as {string} with a wrong second factor")
    public void signInWithWrongSecondFactor(String email) {
        signIn(email, TEST_PASSWORD, secondFactor(20));
        assertThat(codeField()).as("the code is asked for again").isPresent();
    }

    @When("the Staff User enters the email address {string}")
    public void enterEmailAddress(String email) {
        enteredAddresses.add(email);
        openWindow().navigate(SignInView.class);
        enterEmail(email);
    }

    @When("the Staff User asks to sign in with an email address of {int} characters")
    public void askToSignInWithLength(int length) {
        enterEmailAddress(emailAddressOfLength(length));
        // UC-011 A11: an email address that is not valid gets no password field
        if (passwordField().isPresent()) {
            enterPassword(TEST_PASSWORD);
        }
    }

    @When("the Staff User chooses {string}")
    public void choose(String activity) {
        window.test(window.find(Button.class).withText(activity).single()).click();
    }

    // --- Passkeys (A1, A4, A8) ---

    @Given("this device holds the Passkey of {string}")
    public void deviceHoldsPasskey(String email) {
        passkeyHolder = email;
        List<String> passkey = PASSKEYS.get(email);
        long counter = jdbcClient.sql("select passkey_signature_count from sign_in_method where passkey_credential_id = :id")
                .param("id", passkey.getFirst()).query(Long.class).single();
        browser.authenticator().holdPasskey(passkey.get(0), passkey.get(1), passkey.get(2), counter);
        enteredAddresses.add(email);
    }

    @Given("this device holds a Passkey the platform does not know")
    public void deviceHoldsUnknownPasskey() {
        browser.authenticator().createUnknownPasskey();
    }

    @When("the Staff User signs in with the Passkey on this device")
    public void signInWithPasskey() {
        signInWithPasskey(passkeyHolder);
    }

    /** UC-011 steps 2-4: the email address, then the Passkey; the device chooses among its own Passkeys. */
    public void signInWithPasskey(String email) {
        enterEmailAddress(email);
        window.test(window.find(Button.class).withText("Aanmelden met een passkey").single()).click();
    }

    @When("the Staff User chooses the Passkey that this device offers on the email address")
    public void choosePasskeyFromAutofill() {
        window();
        browser.choosePasskeyFromAutofill();
    }

    // --- BR-010 ---

    @Then("the email address offers the Passkeys of this device")
    public void emailOffersPasskeys() {
        EmailField email = window().find(EmailField.class).single();
        assertThat(email.getElement().getAttribute("autocomplete")).isEqualTo("username webauthn");
        assertThat(browser.offersPasskeyAutofill()).as("a conditional Passkey request is pending").isTrue();
    }

    @Then("the screen offers the Passkey and the password")
    public void offersPasskeyAndPassword() {
        assertThat(window().find(Button.class).withText("Aanmelden met een passkey").exists()).isTrue();
        assertThat(passwordField()).isPresent();
    }

    @Then("the password is not asked for")
    public void passwordNotAsked() {
        assertThat(passwordField()).isEmpty();
        assertThat(window().find(Button.class).withText("Aanmelden met een passkey").exists()).isFalse();
    }

    @Then("the screen is the same as after the email address {string}")
    public void sameScreenAs(String other) {
        List<String> screen = screen();
        enterEmailAddress(other);
        assertThat(screen).isEqualTo(screen());
    }

    // UC-011 BR-010: what the sign-in shows, every component with its label and text, without the entered value
    private List<String> screen() {
        BrowserlessUIContext current = window();
        return current.find(Component.class, current.find(SignInView.class).single()).all().stream()
                .filter(component -> !component.getElement().isTextNode() && component.isVisible())
                .map(component -> component.getClass().getSimpleName() + "|"
                        + component.getElement().getProperty("label", "") + "|"
                        + (component instanceof HasText text ? text.getText() : "") + "|"
                        + component.getElement().getAttribute("autocomplete"))
                .toList();
    }

    @When("the Staff User does not confirm the Passkey on this device")
    public void doesNotConfirmPasskey() {
        browser.authenticator().behave(TestAuthenticator.Behaviour.CANCEL);
        signInWithPasskey();
    }

    @When("the device answers with a signature that does not belong to the Passkey")
    public void answersWithWrongSignature() {
        browser.authenticator().behave(TestAuthenticator.Behaviour.WRONG_SIGNATURE);
        signInWithPasskey();
    }

    @Then("the Security Audit Log records a Failed Sign-in without a User Account")
    public void auditRecordsFailedSignInWithoutAccount() {
        assertThat(jdbcClient.sql("""
                select count(*) from security_audit_log_entry where event_type = 'Failed Sign-in'
                  and user_account_id is null and subject_email is null and occurred_at >= :since""")
                .param("since", auditStart).query(Integer.class).single()).isPositive();
    }

    @Then("the Security Audit Log records no sign-in of {string}")
    public void auditRecordsNoSignIn(String email) {
        assertThat(auditEntries("Sign-in", "user_account_id = (select id from user_account where email = :email)",
                email)).isZero();
    }

    @Then("the Passkey of {string} holds the signature counter the device reported")
    public void passkeyHoldsCounter(String email) {
        assertThat(browser.authenticator().signatureCount()).isPositive();
        assertThat(jdbcClient.sql("select passkey_signature_count from sign_in_method where passkey_credential_id = :id")
                .param("id", PASSKEYS.get(email).getFirst()).query(Long.class).single())
                .isEqualTo(browser.authenticator().signatureCount());
    }

    @Then("the Passkey of {string} was last used now")
    public void passkeyLastUsedNow(String email) {
        // UC-011 step 6: the moment the Passkey was last used (UC-048 step 2)
        assertThat(jdbcClient.sql("select passkey_last_used_at from sign_in_method where passkey_credential_id = :id")
                .param("id", PASSKEYS.get(email).getFirst()).query(OffsetDateTime.class).single())
                .isAfterOrEqualTo(scenarioStart);
    }

    @Given("password sign-in for {string} has failed {int} times")
    public void hasFailed(String email, int times) {
        for (int i = 0; i < times; i++) {
            signInWithWrongPassword(email);
        }
        assertThat(result()).isEqualTo("Aanmelden mislukt. Controleer je gegevens en probeer opnieuw.");
        lastFailedAddress = email.toLowerCase(Locale.ROOT);
    }

    @Given("password sign-in for {string} is blocked")
    public void isBlocked(String email) {
        hasFailed(email, 4);
        signInWithWrongPassword(email);
        assertThat(result()).isEqualTo("Te veel mislukte pogingen. Probeer opnieuw over 15 minuten.");
        blockEnd = blockedUntil(email);
        if (jdbcClient.sql("select count(*) from user_account where lower(email) = lower(:email)")
                .param("email", email).query(Integer.class).single() > 0) {
            expectedBlockReports++;
        }
        waitForBlockReports();
        Mockito.reset(actor.emailService());
    }

    @Given("the fifth failure for {string} was {int} minutes and {int} seconds ago")
    public void fifthFailureWasAgo(String email, int minutes, int seconds) {
        OffsetDateTime fifth = OffsetDateTime.now().minusMinutes(minutes).minusSeconds(seconds);
        jdbcClient.sql("update password_sign_in_block set blocked_until = :until where email_address = :email")
                .param("until", fifth.plusMinutes(15)).param("email", email.toLowerCase(Locale.ROOT)).update();
    }

    @Given("those failures are {int} minutes old")
    public void failuresAreOld(int minutes) {
        failuresAreOld(minutes, 0);
    }

    @Given("those failures are {int} minutes and {int} seconds old")
    public void failuresAreOld(int minutes, int seconds) {
        jdbcClient.sql("update password_sign_in_failure set failed_at = :at where email_address = :email")
                .param("at", OffsetDateTime.now().minusMinutes(minutes).minusSeconds(seconds))
                .param("email", lastFailedAddress).update();
    }

    // --- UC-011 BR-005: answer times ---

    @When("password sign-ins are measured, each for another email address: 20 without a User Account, 20 of User Accounts that are not active, and 20 with a wrong password for active User Accounts")
    public void measurePasswordSignIns() {
        answerTimes = List.of(
                measure(numbered("tijd.geen.%d@example.test", 1), TEST_PASSWORD),
                measure(numbered("tijd.uit.%d@example.test", 21), TEST_PASSWORD),
                measure(numbered("tijd.actief.%d@example.test", 1), "Verkeerd-2027!"));
    }

    @When("attempts that start a block are measured, each for another email address: 20 of User Accounts and 20 without a User Account")
    public void measureBlockStartingAttempts() {
        List<String> withAccount = numbered("tijd.blok.%d@example.test", 41);
        List<String> withoutAccount = numbered("tijd.geenblok.%d@example.test", 1);
        for (String address : concat(withAccount, withoutAccount)) {
            for (int i = 0; i < 4; i++) {
                signInWithWrongPassword(address);
            }
        }
        expectedBlockReports = withAccount.size();
        answerTimes = List.of(measure(withAccount, "Verkeerd-2027!"), measure(withoutAccount, "Verkeerd-2027!"));
    }

    @Then("the median answer times differ from each other by less than 100 ms")
    public void mediansDiffer() {
        List<Long> medians = answerTimes.stream().map(SignInSteps::median).toList();
        long spread = medians.stream().mapToLong(Long::longValue).max().orElseThrow()
                - medians.stream().mapToLong(Long::longValue).min().orElseThrow();
        assertThat(Duration.ofNanos(spread)).as("medians %s ns", medians).isLessThan(Duration.ofMillis(100));
    }

    // --- outcomes on the screen ---

    @Then("the dashboard of {string} is shown")
    public void dashboardIsShown(String activity) {
        assertThat(window.find(DashboardView.class).exists()).as("dashboard").isTrue();
        assertThat(window.find(H1.class).single().getText()).isEqualTo(activity);
    }

    @Then("no dashboard is shown")
    public void noDashboard() {
        assertThat(window.find(DashboardView.class).exists()).isFalse();
    }

    @Then("the Staff User is asked for the verification code")
    public void askedForCode() {
        assertThat(codeField()).as("the field Verificatiecode").isPresent();
        assertThat(window.find(EmailField.class).exists()).as("email and password are gone").isFalse();
    }

    @Then("no verification code is asked for")
    public void noCodeAsked() {
        assertThat(codeField()).isEmpty();
    }

    @Then("the reminder {string} is shown with the choices {string} and {string}")
    public void reminderIsShown(String text, String first, String second) {
        assertThat(window.find(SecondFactorReminderView.class).exists()).as("reminder").isTrue();
        SecondFactorReminderView view = window.find(SecondFactorReminderView.class).single();
        assertThat(window.find(Paragraph.class).id("second-factor-reminder").getText()).isEqualTo(text);
        assertThat(window.find(Button.class, view).all().stream().map(Button::getText))
                .containsExactly(first, second);
    }

    @Then("no reminder is shown")
    public void noReminder() {
        assertThat(window.find(SecondFactorReminderView.class).exists()).isFalse();
    }

    @Then("the screen shows the message {string} with the choice {string}")
    public void notEnabledMessage(String text, String choice) {
        assertThat(window.find(Paragraph.class).id("second-factor-not-enabled").getText()).isEqualTo(text);
        assertThat(window.findInView(Button.class).withText(choice).exists()).as(choice).isTrue();
    }

    @Then("the screen shows no message about two-step verification")
    public void noNotEnabledMessage() {
        assertThat(window.find(Paragraph.class).withId("second-factor-not-enabled").exists()).isFalse();
    }

    @Then("the sign-in is offered")
    public void signInIsOffered() {
        assertThat(window.find(SignInView.class).exists()).isTrue();
    }

    @Then("the sign-in is refused with the message {string}")
    public void signInIsRefused(String message) {
        assertThat(window.find(SignInView.class).exists()).as("still on the sign-in").isTrue();
        assertThat(result()).isEqualTo(message);
    }

    @Then("the email address is marked with the message {string}")
    public void emailAddressIsMarked(String message) {
        EmailField email = window.find(EmailField.class).single();
        assertThat(email.isInvalid()).isTrue();
        assertThat(email.getErrorMessage()).isEqualTo(message);
        assertThat(result()).isEmpty();
    }

    @Then("the Staff User is signed in and sees the message {string}")
    public void signedInWithMessage(String message) {
        assertThat(window.find(DashboardView.class).exists()).as("signed in").isTrue();
        assertThat(window.find(Paragraph.class).id("no-activity").getText()).isEqualTo(message);
    }

    @Then("the platform functions are offered")
    public void platformFunctionsOffered() {
        assertThat(window.find(RouterLink.class).withText("Account aanmaken").exists()).isTrue();
    }

    @Then("the platform functions are not offered")
    public void platformFunctionsNotOffered() {
        assertThat(window.find(RouterLink.class).withText("Account aanmaken").exists()).isFalse();
    }

    @Then("the Staff User is asked to choose one of {string} and {string}")
    public void askedToChoose(String first, String second) {
        assertThat(window.find(ChooseActivityView.class).exists()).as("choice").isTrue();
        ChooseActivityView view = window.find(ChooseActivityView.class).single();
        assertThat(window.find(Button.class, view).all().stream().map(Button::getText))
                .containsExactlyInAnyOrder(first, second);
    }

    // --- outcomes in the data ---

    @Then("the Security Audit Log records the sign-in of {string}")
    public void auditRecordsSignIn(String email) {
        assertThat(auditEntries("Sign-in", "user_account_id = (select id from user_account where email = :email)",
                email)).isEqualTo(1);
    }

    @Then("the Security Audit Log records a Failed Sign-in for {string}")
    public void auditRecordsFailedSignIn(String email) {
        assertThat(auditEntries("Failed Sign-in", "subject_email = lower(:email)", email)).isPositive();
    }

    @Then("no Failed Sign-in is recorded for {string}")
    public void noFailedSignIn(String email) {
        assertThat(auditEntries("Failed Sign-in", "lower(subject_email) = lower(:email)", email)).isZero();
    }

    @Then("{int} failed password sign-in(s) count(s) for {string}")
    public void failuresCount(int count, String email) {
        assertThat(jdbcClient.sql("select count(*) from password_sign_in_failure where email_address = lower(:email)")
                .param("email", email).query(Integer.class).single()).isEqualTo(count);
    }

    @Then("the moment of the last sign-in of {string} is set")
    public void lastSignInIsSet(String email) {
        OffsetDateTime at = lastSignIn(email);
        assertThat(at).isNotNull().isAfterOrEqualTo(scenarioStart);
    }

    @Then("this browser stays known to {string} for another year")
    public void staysKnownForAnotherYear(String email) {
        // UC-011 BR-006: the sign-in stores the identifier again, for another year, and renews the device
        assertThat(browser.timesStored()).isGreaterThanOrEqualTo(2);
        assertThat(jdbcClient.sql("""
                select max(d.last_seen_at) from known_device d join user_account u on u.id = d.user_account_id
                where u.email = :email""").param("email", email).query(OffsetDateTime.class).single())
                .isAfterOrEqualTo(scenarioStart);
    }

    @Then("{string} is remembered as the Activity selected last of {string}")
    public void rememberedAsSelectedLast(String activity, String email) {
        assertThat(jdbcClient.sql("""
                select a.name from user_account u join activity a on a.id = u.last_selected_activity_id
                where u.email = :email""").param("email", email).query(String.class).optional()).contains(activity);
    }

    @Then("the User Account of {string} is still in status {string}")
    public void stillInStatus(String email, String status) {
        assertThat(jdbcClient.sql("select status from user_account where email = :email").param("email", email)
                .query(String.class).single()).isEqualTo(status);
    }

    @Then("password sign-in for {string} is blocked for 15 minutes")
    public void blockedFor15Minutes(String email) {
        OffsetDateTime failedAt = jdbcClient.sql("""
                select max(occurred_at) from security_audit_log_entry
                where event_type = 'Failed Sign-in' and subject_email = lower(:email)""")
                .param("email", email).query(OffsetDateTime.class).single();
        assertThat(Duration.between(failedAt, blockedUntil(email))).isEqualTo(Duration.ofMinutes(15));
        if (jdbcClient.sql("select count(*) from user_account where lower(email) = lower(:email)")
                .param("email", email).query(Integer.class).single() > 0) {
            expectedBlockReports++;
        }
    }

    @Then("the block of {string} still ends 15 minutes after the fifth failure")
    public void blockNotExtended(String email) {
        assertThat(blockedUntil(email)).isEqualTo(blockEnd);
    }

    @Then("every Platform Host receives the acknowledgement-only notification {string}")
    public void everyPlatformHostIsNotified(String text) {
        expectedBlockReports = Math.max(expectedBlockReports, 1);
        waitForBlockReports();
        String message = text.replace("<moment>", blockMoment());
        for (long host : activePlatformHosts()) {
            assertThat(jdbcClient.sql("""
                    select count(*) from notification
                    where recipient_id = :host and message = :message and platform_level and not action_required
                      and created_at >= :since""")
                    .param("host", host).param("message", message).param("since", scenarioStart)
                    .query(Integer.class).single()).as("notification of Platform Host %d", host).isEqualTo(1);
        }
    }

    @Then("every Platform Host is sent an email with the subject {string} and the text {string}")
    public void everyPlatformHostIsEmailed(String subject, String text) {
        List<Long> hosts = activePlatformHosts();
        verify(actor.emailService(), timeout(10_000).atLeast(hosts.size())).send(any(MimeMessagePreparator.class));
        String expected = text.replace("<moment>", blockMoment());
        List<String> recipients = jdbcClient.sql("select email from user_account where id in (:hosts)")
                .param("hosts", hosts).query(String.class).list();
        for (String recipient : recipients) {
            assertThat(sentEmails().stream().filter(sent -> sent.getTo()[0].equals(recipient)
                    && subject.equals(sent.getSubject()) && expected.equals(sent.getText())))
                    .as("email to %s", recipient).hasSize(1);
        }
    }

    @Then("no Platform Host is told about a block")
    public void noBlockReport() throws InterruptedException {
        Thread.sleep(500);
        assertThat(jdbcClient.sql("select count(*) from notification where message like :start and created_at >= :since")
                .param("start", BLOCK_REPORT_START + "%").param("since", scenarioStart).query(Integer.class).single())
                .isZero();
        assertThat(sentEmails()).noneMatch(sent -> BLOCK_REPORT_SUBJECT.equals(sent.getSubject()));
    }

    @Then("the sign-in notification is sent to {string} with the subject {string} and the text {string}")
    public void signInNotificationIsSent(String email, String subject, String text) {
        List<SimpleMailMessage> sent = sentEmails().stream().filter(each -> each.getTo()[0].equals(email)).toList();
        assertThat(sent).hasSize(1);
        assertThat(sent.getFirst().getSubject()).isEqualTo(subject);
        assertThat(sent.getFirst().getText()).isEqualTo(text.replace("<moment>", signInMoment(email)));
    }

    @Then("a sign-in notification is sent to {string}")
    public void aSignInNotificationIsSent(String email) {
        assertThat(sentEmails()).anyMatch(sent -> sent.getTo()[0].equals(email)
                && SIGN_IN_NOTIFICATION_SUBJECT.equals(sent.getSubject()));
    }

    @Then("no sign-in notification is sent")
    public void noSignInNotification() {
        assertThat(sentEmails()).noneMatch(sent -> SIGN_IN_NOTIFICATION_SUBJECT.equals(sent.getSubject()));
    }

    @Then("the sign-in notification names the device {string}")
    public void signInNotificationNamesDevice(String device) {
        signInNotificationIsSent("sam.staff@example.test", SIGN_IN_NOTIFICATION_SUBJECT,
                "Dag Sam Staff, je account is aangemeld op <moment> vanaf " + device
                        + ". Was jij dit niet? Neem dan contact op met een Platform Host.");
    }

    @Then("{string} holds the role {string} in {string}")
    public void holdsRole(String email, String role, String activity) {
        assertThat(jdbcClient.sql("""
                select r.role from activity_role r join user_account u on u.id = r.user_account_id
                join activity a on a.id = r.activity_id where u.email = :email and a.name = :activity""")
                .param("email", email).param("activity", activity).query(String.class).list()).containsExactly(role);
    }

    @Then("{string} holds no role in {string}")
    public void holdsNoRole(String email, String activity) {
        holdsRoles(email, activity).isEmpty();
    }

    private org.assertj.core.api.ListAssert<String> holdsRoles(String email, String activity) {
        return assertThat(jdbcClient.sql("""
                select r.role from activity_role r join user_account u on u.id = r.user_account_id
                join activity a on a.id = r.activity_id where u.email = :email and a.name = :activity""")
                .param("email", email).param("activity", activity).query(String.class).list());
    }

    @Then("no Pending Assignment remains for {string}")
    public void noPendingAssignment(String email) {
        assertThat(jdbcClient.sql("select count(*) from pending_assignment where lower(email) = lower(:email)")
                .param("email", email).query(Integer.class).single()).isZero();
    }

    @Then("the Security Audit Log records the role change of {string} to {string} in {string}")
    public void auditRecordsRoleChange(String email, String role, String activity) {
        assertThat(jdbcClient.sql("""
                select count(*) from security_audit_log_entry e join user_account u on u.id = e.user_account_id
                join activity a on a.id = e.activity_id
                where e.event_type = 'Role Change' and u.email = :email and a.name = :activity
                  and e.details = :role and e.occurred_at >= :since""")
                .param("email", email).param("activity", activity).param("role", role).param("since", auditStart)
                .query(Integer.class).single()).isEqualTo(1);
    }

    @Then("the Security Audit Log records that the access of {string} to {string} was removed")
    public void auditRecordsAccessRemoved(String email, String activity) {
        assertThat(jdbcClient.sql("""
                select count(*) from security_audit_log_entry e join user_account u on u.id = e.user_account_id
                join activity a on a.id = e.activity_id
                where e.event_type = 'Access Removed' and u.email = :email and a.name = :activity
                  and e.occurred_at >= :since""")
                .param("email", email).param("activity", activity).param("since", auditStart)
                .query(Integer.class).single()).isEqualTo(1);
    }

    @Then("the notifications of {string} about {string} are hidden")
    public void notificationsAreHidden(String email, String activity) {
        assertThat(jdbcClient.sql("""
                select count(*) from notification n join user_account u on u.id = n.recipient_id
                join activity a on a.id = n.activity_id
                where u.email = :email and a.name = :activity and n.hidden_at is null""")
                .param("email", email).param("activity", activity).query(Integer.class).single()).isZero();
    }

    @Then("the notification that {string} has no Primary Supervisor is closed as {string}")
    public void noPrimarySupervisorNotificationClosed(String activity, String outcome) {
        // every copy of the notification group, none left open
        assertThat(jdbcClient.sql("""
                select coalesce(n.outcome, 'open') from notification n join activity a on a.id = n.activity_id
                where a.name = :activity and n.notification_type = 'No Primary Supervisor'""")
                .param("activity", activity).query(String.class).list()).isNotEmpty().containsOnly(outcome);
    }

    // --- UC-011 A13 ---

    @When("the Staff User opens the operational application")
    public void opensApplication() {
        window().getUI().navigate("app");
    }

    @Then("the message {string} is shown with the setup of a Second Factor, without the choice {string}")
    public void setUpRequired(String message, String choice) {
        BrowserlessUIContext current = window();
        assertThat(current.find(SetUpSecondFactorView.class).exists()).as("setup").isTrue();
        SetUpSecondFactorView view = current.find(SetUpSecondFactorView.class).single();
        assertThat(current.find(Paragraph.class).id("second-factor-required").getText()).isEqualTo(message);
        assertThat(current.find(Button.class, view).withText(choice).exists()).isFalse();
    }

    @Then("nothing of the operational application or the platform functions is shown")
    public void nothingShown() {
        BrowserlessUIContext current = window();
        assertThat(current.find(DashboardView.class).exists()).as("dashboard").isFalse();
        assertThat(current.find(RouterLink.class).exists()).as("navigation").isFalse();
        current.getUI().navigate("user-accounts/new");
        assertThat(current.find(CreateUserAccountView.class).exists()).as("platform function").isFalse();
    }

    // --- helpers ---

    /** The window of the Staff User who signed in, or tried to, in this scenario. */
    public BrowserlessUIContext window() {
        assertThat(window).as("a window is open").isNotNull();
        window.activate();
        return window;
    }

    /** UC-011 A2: signs in with the test password and, when asked for, the code of the test secret. */
    public void signInAs(String email) {
        signInWithRightPassword(email);
    }

    /** UC-045 A1: the session of the window ends, as after 30 minutes without an action; the browser stays. */
    public void endSession() {
        window.getUser().close();
        windows.remove(window);
        window = null;
    }

    BrowserlessUIContext openWindow() {
        window = app.newUser().newWindow();
        windows.add(window);
        window.activate();
        window.getUI().setLocale(Locale.of("nl"));
        return window;
    }

    /** UC-011 A2: the email address and password, and then the code when the sign-in asks for it (A2 step 3). */
    private void signIn(String email, String password, String secondFactor) {
        signInWithPasswordOnly(email, password);
        if (codeField().isPresent()) {
            enterCode(secondFactor);
        }
    }

    public void signInWithPasswordOnly(String email, String password) {
        enterEmailAddress(email);
        enterPassword(password);
    }

    /** UC-011 step 2 and A2 step 1 on the sign-in shown in the window: the email address, then the password. */
    public void signInHere(String email, String password) {
        enteredAddresses.add(email);
        enterEmail(email);
        enterPassword(password);
    }

    // UC-011 step 2: the email address first
    private void enterEmail(String email) {
        window.test(window.find(EmailField.class).single()).setValue(email);
        window.test(window.find(Button.class).withText("Verder").single()).click();
    }

    // UC-011 A2 step 1: the password for the email address of step 2
    private void enterPassword(String password) {
        window.test(passwordField().orElseThrow()).setValue(password);
        window.test(window.find(Button.class).withText("Aanmelden").single()).click();
    }

    private Optional<PasswordField> passwordField() {
        return window.find(PasswordField.class).all().stream().findFirst();
    }

    public void enterCode(String code) {
        window.test(codeField().orElseThrow()).setValue(code);
        window.test(window.find(Button.class).withText("Aanmelden").single()).click();
    }

    Optional<TextField> codeField() {
        if (window.find(SignInView.class).exists() == false) {
            return Optional.empty();
        }
        return window.find(TextField.class).withCaption("Verificatiecode").all().stream().findFirst();
    }

    private List<Long> measure(List<String> addresses, String password) {
        List<Long> times = new ArrayList<>();
        for (String address : addresses) {
            enteredAddresses.add(address);
            openWindow().navigate(SignInView.class);
            enterEmail(address);
            window.test(passwordField().orElseThrow()).setValue(password);
            Button signIn = window.find(Button.class).withText("Aanmelden").single();
            long start = System.nanoTime();
            window.test(signIn).click();
            times.add(System.nanoTime() - start);
        }
        return times;
    }

    @Then("the refusal is no longer shown")
    public void refusalNoLongerShown() {
        assertThat(result()).isEmpty();
    }

    private String result() {
        // the outcome of the last sign-in action is the newest toast
        List<String> toasts = window.find(Notification.class).all().stream().map(n -> window.test(n).getText())
                .toList();
        return toasts.isEmpty() ? "" : toasts.getLast();
    }

    private int auditEntries(String type, String condition, String email) {
        return jdbcClient.sql("select count(*) from security_audit_log_entry where event_type = :type and "
                + condition + " and occurred_at >= :since")
                .param("type", type).param("email", email).param("since", auditStart).query(Integer.class).single();
    }

    private OffsetDateTime blockedUntil(String email) {
        return jdbcClient.sql("select blocked_until from password_sign_in_block where email_address = lower(:email)")
                .param("email", email).query(OffsetDateTime.class).single();
    }

    private OffsetDateTime lastSignIn(String email) {
        return jdbcClient.sql("select last_sign_in_at from user_account where email = :email").param("email", email)
                .query(OffsetDateTime.class).single();
    }

    // UC-011 BR-008: the moment of the block, the fifth failure, in whole seconds
    private String blockMoment() {
        OffsetDateTime blockedAt = jdbcClient.sql("""
                select max(blocked_until) from password_sign_in_block where email_address in (:addresses)""")
                .param("addresses", lowerCase(enteredAddresses)).query(OffsetDateTime.class).single().minusMinutes(15);
        return MOMENT.format(blockedAt.truncatedTo(ChronoUnit.SECONDS).atZoneSameInstant(BRUSSELS));
    }

    // UC-011 BR-007: the last sign-in moment set in step 6
    String signInMoment(String email) {
        return MOMENT.format(lastSignIn(email).truncatedTo(ChronoUnit.SECONDS).atZoneSameInstant(BRUSSELS));
    }

    private List<Long> activePlatformHosts() {
        return jdbcClient.sql("select id from user_account where platform_host and status = 'Active' order by id")
                .query(Long.class).list();
    }

    private List<SimpleMailMessage> sentEmails() {
        return actor.sentEmails();
    }

    /** Waits until the block reports this scenario started have reached the Notification Centres. */
    private void waitUntilIdle() {
        long deadline = System.nanoTime() + Duration.ofSeconds(20).toNanos();
        while (System.nanoTime() < deadline && (taskExecutor.getActiveCount() > 0
                || !taskExecutor.getThreadPoolExecutor().getQueue().isEmpty())) {
            try {
                Thread.sleep(20);
            }
            catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private void waitForBlockReports() {
        if (expectedBlockReports == 0) {
            return;
        }
        int expected = expectedBlockReports * activePlatformHosts().size();
        long deadline = System.nanoTime() + Duration.ofSeconds(20).toNanos();
        while (System.nanoTime() < deadline && jdbcClient.sql(
                "select count(*) from notification where message like :start and created_at >= :since")
                .param("start", BLOCK_REPORT_START + "%").param("since", scenarioStart)
                .query(Integer.class).single() < expected) {
            try {
                Thread.sleep(50);
            }
            catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    /** The code of the second factor of the test data, offset by a number of 30-second steps from now. */
    private static String secondFactor(int stepOffset) {
        return code(SECOND_FACTOR_SECRET, stepOffset);
    }

    /** The code of a Second Factor secret (RFC 6238), offset by a number of 30-second steps from now. */
    public static String code(String secret, int stepOffset) {
        try {
            byte[] key = base32(secret);
            // the platform checks the code a moment later: start in a period that has time left, so the offset holds
            long left = 30_000 - System.currentTimeMillis() % 30_000;
            if (left < 3_000) {
                Thread.sleep(left + 50);
            }
            long step = System.currentTimeMillis() / 30_000 + stepOffset;
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(ByteBuffer.allocate(8).putLong(step).array());
            int offset = hash[hash.length - 1] & 0x0f;
            int binary = ((hash[offset] & 0x7f) << 24) | ((hash[offset + 1] & 0xff) << 16)
                    | ((hash[offset + 2] & 0xff) << 8) | (hash[offset + 3] & 0xff);
            return String.format("%06d", binary % 1_000_000);
        }
        catch (java.security.GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(ex);
        }
    }

    private static byte[] base32(String text) {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
        ByteBuffer out = ByteBuffer.allocate(text.length() * 5 / 8);
        int buffer = 0;
        int bits = 0;
        for (char c : text.toCharArray()) {
            buffer = (buffer << 5) | alphabet.indexOf(c);
            bits += 5;
            if (bits >= 8) {
                out.put((byte) (buffer >> (bits - 8)));
                bits -= 8;
            }
        }
        return out.array();
    }

    private static List<String> numbered(String pattern, int first) {
        List<String> addresses = new ArrayList<>();
        for (int i = first; i < first + 20; i++) {
            addresses.add(pattern.formatted(i));
        }
        return addresses;
    }

    private static List<String> concat(List<String> first, List<String> second) {
        List<String> all = new ArrayList<>(first);
        all.addAll(second);
        return all;
    }

    private static Set<String> lowerCase(Collection<String> addresses) {
        Set<String> lower = new LinkedHashSet<>();
        addresses.forEach(address -> lower.add(address.strip().toLowerCase(Locale.ROOT)));
        return lower;
    }

    private static long median(List<Long> times) {
        List<Long> sorted = times.stream().sorted().toList();
        return (sorted.get(sorted.size() / 2 - 1) + sorted.get(sorted.size() / 2)) / 2;
    }

    /** A valid email address of exactly the given length, with labels of at most 60 characters. */
    private static String emailAddressOfLength(int length) {
        String prefix = "sam@";
        String suffix = ".example.test";
        int labelsLength = length - prefix.length() - suffix.length();
        StringBuilder labels = new StringBuilder();
        while (labels.length() < labelsLength) {
            int room = labelsLength - labels.length();
            if (!labels.isEmpty()) {
                if (room < 2) {
                    labels.append('x');
                    continue;
                }
                labels.append('.');
                room--;
            }
            labels.append("x".repeat(Math.min(room, 60)));
        }
        return prefix + labels + suffix;
    }
}
