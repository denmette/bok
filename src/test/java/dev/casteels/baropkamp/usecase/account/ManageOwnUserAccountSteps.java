package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;
import dev.casteels.baropkamp.account.SecondFactorSecrets;
import dev.casteels.baropkamp.account.SignedInStaffUser;
import dev.casteels.baropkamp.account.ui.ConfirmEmailChangeView;
import dev.casteels.baropkamp.account.ui.ManageOwnUserAccountView;
import dev.casteels.baropkamp.usecase.ActorSteps;
import dev.casteels.baropkamp.usecase.TestAuthenticator;
import dev.casteels.baropkamp.usecase.TestBrowser;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Steps of UC-048 Manage Own User Account, driving "Mijn account" in the window of {@link SignInSteps}.
 */
public class ManageOwnUserAccountSteps {

    // the test password and Second Factor secret of the test User Accounts (R__uc048_manage_own_user_account.sql)
    private static final String TEST_PASSWORD = "Kampvuur-2027!";
    private static final String SECOND_FACTOR_SECRET = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ";
    private static final String STORED_SECOND_FACTOR =
            "v1:/ta+COA0YOi0wwG87HgygnjrtOjMB8MI+yPAeX4H662af/YQyZ0lv4xKn2fj/x8vzE5hxMTF/EvV+ley";
    private static final String TEST_DATA = "db/migration/R__uc048_manage_own_user_account.sql";
    // UC-011 BR-007: the subject of the sign-in notification, which every sign-in from a new device sends
    private static final String SIGN_IN_NOTIFICATION_SUBJECT = "Nieuwe aanmelding bij Bar op Kamp";

    // UC-011 A7 step 2, BR-008: the block report to the Platform Hosts, sent in the background
    private static final String BLOCK_REPORT_SUBJECT = "Aanmelden geblokkeerd";
    // UC-048 BR-006: the moment as in the notification of UC-011 BR-007
    private static final Pattern MOMENT = Pattern.compile(
            "\\d{1,2} \\p{L}+ \\d{4} om \\d{2}:\\d{2}:\\d{2} \\(Europe/Brussels\\)");
    private static final DateTimeFormatter MOMENT_FORMAT = DateTimeFormatter
            .ofPattern("d MMMM yyyy 'om' HH:mm:ss '(Europe/Brussels)'", Locale.of("nl"));
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.of("nl"));
    private static final ZoneId BRUSSELS = ZoneId.of("Europe/Brussels");
    private static final String STAFF_USER = "dev.casteels.baropkamp.account.ui.StaffUserSession.staffUser";
    private static final long MARA = 900701;

    // the Passkeys of the test data: identifier, private key of the device, user handle
    private static final Map<String, List<String>> PASSKEYS = Map.of(
            "mara.mijn@example.test", List.of("zO5R23AwZ3KiTl1_bkpdsg",
                    "MIGHAgEAMBMGByqGSM49AgEGCCqGSM49AwEHBG0wawIBAQQgocMlIgF7NWM-krB0J7qe0Q8qhOJB_rkZseSQNpjMi-2hRANCAASZFlsbRnTiNQhe-gDDMI6bvHdj2tCFTuAcv5LhgHkAkke6_JWKcccp3_N-3_ge6tks0r_pYn5P_XTTjqFAZdBu",
                    "-tdVMZU1ikCB-UVy7XfgJY1fAZ5jcrO4lFsU0EMqmqKtzixxZ8PJ8z-0dWfLg_0qtKMe79t2dHe4TXmZnsRHOg"),
            "piet.passkey@example.test", List.of("bKqxst7FTYrUs7ddeW-vUw",
                    "MIGHAgEAMBMGByqGSM49AgEGCCqGSM49AwEHBG0wawIBAQQgrBkUImehZrii1H_daJGo7ltwYT180WCoI8ZNkVdqHvmhRANCAAS9Za6mIXkolOr9Xp5Fo-WWxldqKL565-AU0q8vOiHU5babMCZ3d_X-TYOHO4wRVVIrpgGvueNQn3IggstdkuP1",
                    "wTZii1S0rXPMCron1SYpJlnwo9Uci3HpGzG7Pbs7QIwfqBqhbtzkzk_6Cp_Vj8dyBvEuumMdqdweE1kzT2wBTw"));

    private final SignInSteps signIn;
    private final ActorSteps actor;
    private final TestBrowser browser;
    private final JdbcClient jdbcClient;
    private final PasswordEncoder passwordEncoder;
    private final SecondFactorSecrets secondFactorSecrets;

    private OffsetDateTime scenarioStart;
    private String newSecret;
    private List<Long> otherPlatformHosts = List.of();
    private String link;

    public ManageOwnUserAccountSteps(SignInSteps signIn, ActorSteps actor, TestBrowser browser,
            JdbcClient jdbcClient, PasswordEncoder passwordEncoder, SecondFactorSecrets secondFactorSecrets) {
        this.signIn = signIn;
        this.actor = actor;
        this.browser = browser;
        this.jdbcClient = jdbcClient;
        this.passwordEncoder = passwordEncoder;
        this.secondFactorSecrets = secondFactorSecrets;
    }

    @Before
    public void startScenario() {
        scenarioStart = OffsetDateTime.now();
    }

    @After("@UC-048")
    public void restoreTestData() {
        if (!otherPlatformHosts.isEmpty()) {
            jdbcClient.sql("update user_account set platform_host = true where id in (:ids)")
                    .param("ids", otherPlatformHosts).update();
        }
        jdbcClient.sql("delete from known_device where user_account_id between 900700 and 900799").update();
        try {
            jdbcClient.sql(new ClassPathResource(TEST_DATA).getContentAsString(StandardCharsets.UTF_8)).update();
        }
        catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    // --- signing in ---

    @Given("{string} has signed in {int} minutes ago")
    public void signedInMinutesAgo(String email, int minutes) {
        signIn.signInAs(email);
        signedInBefore(Duration.ofMinutes(minutes));
    }

    @Given("{string} has signed in {int} minutes and {int} seconds ago")
    public void signedInMinutesAndSecondsAgo(String email, int minutes, int seconds) {
        signIn.signInAs(email);
        signedInBefore(Duration.ofMinutes(minutes).plusSeconds(seconds));
    }

    @Given("{string} has signed in with the Passkey on this device")
    public void signedInWithPasskey(String email) {
        holdPasskey(email);
        signIn.signInWithPasskey(email);
    }

    @Given("{string} has signed in with the Passkey on this device {int} minutes ago")
    public void signedInWithPasskeyMinutesAgo(String email, int minutes) {
        signedInWithPasskey(email);
        signedInBefore(Duration.ofMinutes(minutes));
    }

    @Given("this device holds the Passkey {string} of {string}")
    public void deviceHoldsPasskey(String label, String email) {
        assertThat(jdbcClient.sql("""
                select passkey_label from sign_in_method
                where method_type = 'Passkey' and passkey_credential_id = :id""")
                .param("id", PASSKEYS.get(email).getFirst()).query(String.class).single()).isEqualTo(label);
        holdPasskey(email);
    }

    private void holdPasskey(String email) {
        List<String> passkey = PASSKEYS.get(email);
        long counter = jdbcClient.sql("select passkey_signature_count from sign_in_method where passkey_credential_id = :id")
                .param("id", passkey.getFirst()).query(Long.class).single();
        browser.authenticator().holdPasskey(passkey.get(0), passkey.get(1), passkey.get(2), counter);
    }

    // UC-048 BR-002: the sign-in of this session took place that long ago
    private void signedInBefore(Duration ago) {
        window();
        SignedInStaffUser staffUser = (SignedInStaffUser) VaadinSession.getCurrent().getAttribute(STAFF_USER);
        VaadinSession.getCurrent().setAttribute(STAFF_USER, new SignedInStaffUser(staffUser.userAccountId(),
                staffUser.name(), staffUser.email(), staffUser.platformHost(), OffsetDateTime.now().minus(ago)));
    }

    // --- step 1 and 2 ---

    @When("a visitor who is not signed in opens {string}")
    public void visitorOpens(String menuEntry) {
        signIn.openWindow().getUI().navigate("account");
    }

    // the entry shows the name and the email address, its accessible name (NFR-008); its title names it
    @Then("the navigation offers {string}")
    public void navigationOffers(String menuEntry) {
        assertThat(window().find(RouterLink.class).withAttribute("title", menuEntry).exists()).isTrue();
    }

    @When("the Staff User chooses {string} in the navigation")
    public void chooseInNavigation(String menuEntry) {
        BrowserlessUIContext window = window();
        RouterLink item = window.find(RouterLink.class).withAttribute("title", menuEntry).single();
        window.getUI().navigate(item.getHref());
        assertThat(window.find(ManageOwnUserAccountView.class).exists()).as("Mijn account").isTrue();
    }

    @Then("the account shows the name {string} and the email address {string}")
    public void accountShowsNameAndEmail(String name, String email) {
        assertThat(inView(TextField.class).withCaption("Naam").single().getValue()).isEqualTo(name);
        assertThat(inView(EmailField.class).withCaption("E-mailadres").single().getValue()).isEqualTo(email);
    }

    @Then("the account shows the password with a Second Factor")
    public void accountShowsPasswordWithSecondFactor() {
        assertThat(window().find(Div.class).id("account-password").getChildren().count()).isEqualTo(2);
        assertThat(window().find(Paragraph.class).withId("second-factor-not-enabled").exists()).isFalse();
    }

    @Then("the account shows the Passkey {string} added on {string}")
    public void accountShowsPasskey(String label, String date) {
        assertThat(passkeyRows()).anySatisfy(row -> assertThat(row).startsWith(label).contains(date));
    }

    @Then("the account shows the Passkey {string} added today")
    public void accountShowsPasskeyToday(String label) {
        accountShowsPasskey(label, DATE.format(LocalDate.now(BRUSSELS)));
    }

    @Then("the account shows the message {string} with the choice {string}")
    public void accountShowsMessageWithChoice(String message, String choice) {
        assertThat(inView(Paragraph.class).withText(message).exists()).as(message).isTrue();
        assertThat(inView(Button.class).withText(choice).exists()).as(choice).isTrue();
    }

    @Then("the account shows the message {string}")
    public void accountShowsMessage(String message) {
        assertThat(notifications()).contains(message);
    }

    @Then("the account is shown again with a confirmation")
    public void shownAgainWithConfirmation() {
        assertThat(inView(H2.class).withText("Aanmeldmethoden").exists()).as("the account").isTrue();
        assertThat(notifications()).as("a confirmation").anySatisfy(text -> assertThat(text).isNotBlank());
    }

    @Then("the account is shown again with the confirmation {string}")
    public void shownAgainWithConfirmation(String confirmation) {
        assertThat(inView(H2.class).withText("Aanmeldmethoden").exists()).as("the account").isTrue();
        assertThat(notifications()).contains(confirmation);
    }

    // --- steps 3 to 5, A1, A2 ---

    @When("the Staff User changes the password with the right current password and code to {string} twice")
    public void changePassword(String password) {
        changePassword(TEST_PASSWORD, SignInSteps.code(SECOND_FACTOR_SECRET, 0), password, password);
    }

    @When("the Staff User changes the password with the right current password and code to {string} and {string}")
    public void changePassword(String password, String repeated) {
        changePassword(TEST_PASSWORD, SignInSteps.code(SECOND_FACTOR_SECRET, 0), password, repeated);
    }

    @When("the Staff User changes the password with a wrong current password to {string} twice")
    public void changePasswordWithWrongPassword(String password) {
        changePassword("Verkeerd-2027!", SignInSteps.code(SECOND_FACTOR_SECRET, 0), password, password);
    }

    @When("the Staff User changes the password with the right current password and a wrong code to {string} twice")
    public void changePasswordWithWrongCode(String password) {
        changePassword(TEST_PASSWORD, SignInSteps.code(SECOND_FACTOR_SECRET, 20), password, password);
    }

    private void changePassword(String current, String code, String password, String repeated) {
        click("Wachtwoord wijzigen");
        BrowserlessUIContext window = window();
        window.test(inView(PasswordField.class).withCaption("Huidig wachtwoord").single()).setValue(current);
        window.test(inView(TextField.class).withCaption("Verificatiecode").single()).setValue(code);
        enterNewPassword(password, repeated);
    }

    @When("the Staff User enters the new password {string} twice")
    public void enterNewPasswordTwice(String password) {
        enterNewPassword(password, password);
    }

    private void enterNewPassword(String password, String repeated) {
        BrowserlessUIContext window = window();
        window.test(inView(PasswordField.class).withCaption("Nieuw wachtwoord").single()).setValue(password);
        window.test(inView(PasswordField.class).withCaption("Herhaal het nieuwe wachtwoord").single())
                .setValue(repeated);
        click("Wachtwoord opslaan");
    }

    @Then("the current password is marked with a message")
    public void currentPasswordMarked() {
        assertMarked(inView(PasswordField.class).withCaption("Huidig wachtwoord").single().isInvalid(),
                inView(PasswordField.class).withCaption("Huidig wachtwoord").single().getErrorMessage());
    }

    @Then("the current password is marked with the message {string}")
    public void currentPasswordMarkedWith(String message) {
        PasswordField field = inView(PasswordField.class).withCaption("Huidig wachtwoord").single();
        assertThat(field.isInvalid()).isTrue();
        assertThat(field.getErrorMessage()).isEqualTo(message);
    }

    @Then("the account offers to change the password")
    public void offersPasswordChange() {
        assertThat(inView(Button.class).withText("Wachtwoord wijzigen").exists()).isTrue();
    }

    // UC-048 BR-001: The password of a User Account cannot be removed, only changed.
    @Then("the account does not offer to remove the password")
    public void doesNotOfferPasswordRemoval() {
        List<String> choices = inView(Button.class).all().stream().map(Button::getText)
                .map(text -> text.toLowerCase(Locale.ROOT)).toList();
        assertThat(choices).noneMatch(text -> text.contains("wachtwoord")
                && (text.contains("verwijder") || text.contains("uitschakel")));
        // every remaining choice to remove belongs to a Passkey of the User Account
        String email = inView(EmailField.class).withCaption("E-mailadres").single().getValue();
        assertThat(choices.stream().filter(text -> text.contains("verwijder"))).hasSize(jdbcClient.sql("""
                select count(*) from sign_in_method
                where method_type = 'Passkey' and user_account_id = (select id from user_account where email = :email)""")
                .param("email", email).query(Integer.class).single());
    }

    @Then("the new password is marked with a message")
    public void newPasswordMarked() {
        PasswordField field = inView(PasswordField.class).withCaption("Nieuw wachtwoord").single();
        assertMarked(field.isInvalid(), field.getErrorMessage());
    }

    @Then("the new password shows the hint {string}")
    public void newPasswordShowsHint(String hint) {
        assertThat(inView(PasswordField.class).withCaption("Nieuw wachtwoord").single().getHelperText())
                .isEqualTo(hint);
    }

    @Then("the new password is marked with {string}")
    public void newPasswordMarkedWith(String message) {
        PasswordField field = inView(PasswordField.class).withCaption("Nieuw wachtwoord").single();
        assertThat(field.isInvalid()).isTrue();
        assertThat(field.getErrorMessage()).isEqualTo(message);
    }

    @Then("the verification code is marked with {string}")
    public void codeMarkedWith(String message) {
        TextField field = inView(TextField.class).withCaption("Verificatiecode").single();
        assertThat(field.isInvalid()).isTrue();
        assertThat(field.getErrorMessage()).isEqualTo(message);
    }

    private static void assertMarked(boolean invalid, String message) {
        assertThat(invalid).as("marked").isTrue();
        assertThat(message).as("its message").isNotBlank();
    }

    @Then("the password of {string} is {string}, stored only as an Argon2id hash")
    public void passwordIs(String email, String password) {
        String hash = passwordHash(email);
        // NFR-012: only an Argon2id hash, never the password itself
        assertThat(hash).startsWith("$argon2id$").doesNotContain(password);
        assertThat(passwordEncoder.matches(password, hash)).isTrue();
    }

    @Then("the password of {string} is still {string}")
    public void passwordIsStill(String email, String password) {
        assertThat(passwordEncoder.matches(password, passwordHash(email))).isTrue();
    }

    @Then("{string} has no password")
    public void hasNoPassword(String email) {
        assertThat(jdbcClient.sql("""
                select count(*) from sign_in_method
                where method_type = 'Password' and user_account_id = (select id from user_account where email = :email)""")
                .param("email", email).query(Integer.class).single()).isZero();
    }

    private String passwordHash(String email) {
        return jdbcClient.sql("""
                select credential from sign_in_method
                where method_type = 'Password' and user_account_id = (select id from user_account where email = :email)""")
                .param("email", email).query(String.class).single();
    }

    // --- A3, A4, A15 ---

    @When("the Staff User chooses to replace the Second Factor")
    public void chooseToReplace() {
        click("Tweestapsverificatie vervangen");
    }

    @When("the Staff User chooses to remove the Second Factor")
    public void chooseToRemove() {
        click("Tweestapsverificatie uitschakelen");
    }

    @Then("the setup offers the choice {string} and not the choice {string}")
    public void setupOffersChoice(String choice, String notChoice) {
        assertThat(inView(Button.class).withText(choice).exists()).isTrue();
        assertThat(inView(Button.class).withText(notChoice).exists()).isFalse();
    }

    @When("the Staff User enters the code of the new secret shown")
    public void enterCodeOfNewSecret() {
        newSecret = secretShown();
        enterSetUpCode(SignInSteps.code(newSecret, 0));
    }

    @When("the Staff User enters a wrong code for the new secret shown")
    public void enterWrongCodeOfNewSecret() {
        newSecret = secretShown();
        enterSetUpCode(SignInSteps.code(newSecret, 20));
    }

    private void enterSetUpCode(String code) {
        window().test(inView(TextField.class).withCaption("Verificatiecode").single()).setValue(code);
        click("Inschakelen");
    }

    @Then("the same new secret is still shown")
    public void sameNewSecret() {
        assertThat(secretShown()).isEqualTo(newSecret);
    }

    @Then("the Second Factor of {string} is the new secret, stored encrypted")
    public void secondFactorIsNewSecret(String email) {
        String stored = storedSecondFactor(email);
        // C-024: stored encrypted, never as it was shown
        assertThat(stored).startsWith("v1:").doesNotContain(newSecret);
        assertThat(secondFactorSecrets.decrypt(stored)).isEqualTo(newSecret);
    }

    @Then("the Second Factor of {string} is still the old one")
    public void secondFactorIsOld(String email) {
        assertThat(storedSecondFactor(email)).isEqualTo(STORED_SECOND_FACTOR);
    }

    @Then("the account offers to replace the Second Factor")
    public void offersReplace() {
        assertThat(inView(Button.class).withText("Tweestapsverificatie vervangen").exists()).isTrue();
    }

    @Then("the account does not offer to remove the Second Factor")
    public void doesNotOfferRemove() {
        assertThat(inView(Button.class).withText("Tweestapsverificatie uitschakelen").exists()).isFalse();
    }

    private String storedSecondFactor(String email) {
        return jdbcClient.sql("""
                select second_factor_credential from sign_in_method
                where method_type = 'Password' and user_account_id = (select id from user_account where email = :email)""")
                .param("email", email).query(String.class).optional().orElse(null);
    }

    private String secretShown() {
        return window().find(Span.class).id("second-factor-secret").getText().replace(" ", "");
    }

    // --- A5, A8, A13 ---

    @When("the Staff User adds a Passkey that the device creates")
    public void addPasskey() {
        startAddingPasskey();
        // UC-048 A5 step 1: the Staff User keeps the suggested name (BR-007)
        click("Passkey opslaan");
    }

    @When("the Staff User starts adding a Passkey that the device creates")
    public void startAddingPasskey() {
        click("Passkey toevoegen");
    }

    @When("the Staff User chooses to rename the Passkey {string}")
    public void chooseRename(String label) {
        window().test(passkeyButton(label, "Naam wijzigen").orElseThrow()).click();
    }

    @Then("the account shows the Passkey {string} last used on {string}")
    public void passkeyLastUsed(String label, String date) {
        // UC-048 step 2: the date it was added comes first, the date it was last used after it
        assertThat(passkeyRows()).anySatisfy(row -> assertThat(row).startsWith(label)
                .matches(".* [0-9]+ [a-z]+ [0-9]{4}.* " + date + "$"));
    }

    @Then("the account shows the Passkey {string} last used today")
    public void passkeyLastUsedToday(String label) {
        passkeyLastUsed(label, DATE.format(LocalDate.now(BRUSSELS)));
    }

    @Then("the account shows the Passkey {string} as {string}")
    public void passkeyShownAs(String label, String text) {
        assertThat(passkeyRows()).anySatisfy(row -> assertThat(row).startsWith(label).endsWith(text));
    }

    @Given("{string} is the only active Platform Host")
    public void onlyActivePlatformHost(String email) {
        otherPlatformHosts = jdbcClient.sql("""
                select id from user_account where platform_host and status = 'Active' and email <> :email""")
                .param("email", email).query(Long.class).list();
        if (!otherPlatformHosts.isEmpty()) {
            jdbcClient.sql("update user_account set platform_host = false where id in (:ids)")
                    .param("ids", otherPlatformHosts).update();
        }
    }

    @Then("the account advises {string}")
    public void accountAdvises(String advice) {
        assertThat(window().find(Paragraph.class).id("account-lone-platform-host").getText()).isEqualTo(advice);
    }

    @Then("the account gives no advice for the only Platform Host")
    public void noAdvice() {
        assertThat(window().find(Paragraph.class).withId("account-lone-platform-host").exists()).isFalse();
    }

    @Then("the Security Audit Log records nothing for {string} but the sign-in")
    public void auditRecordsOnlySignIn(String email) {
        assertThat(jdbcClient.sql("""
                select count(*) from security_audit_log_entry
                where event_type <> 'Sign-in' and occurred_at >= :since
                  and user_account_id = (select id from user_account where email = :email)""")
                .param("since", scenarioStart).param("email", email).query(Integer.class).single()).isZero();
    }

    @When("the Staff User adds a Passkey but does not create it on the device")
    public void addPasskeyNotCreated() {
        browser.authenticator().behave(TestAuthenticator.Behaviour.CANCEL);
        click("Passkey toevoegen");
    }

    @When("the Staff User removes the Passkey {string}")
    public void removePasskey(String label) {
        window().test(removeButton(label).orElseThrow()).click();
    }

    @Then("the account does not offer to remove the Passkey {string}")
    public void doesNotOfferPasskeyRemoval(String label) {
        assertThat(removeButton(label)).isEmpty();
    }

    @Then("{string} has {int} Passkey(s)")
    public void hasPasskeys(String email, int count) {
        assertThat(jdbcClient.sql("""
                select count(*) from sign_in_method
                where method_type = 'Passkey' and user_account_id = (select id from user_account where email = :email)""")
                .param("email", email).query(Integer.class).single()).isEqualTo(count);
    }

    @Then("{string} has {int} Passkeys, the new one added today")
    public void hasPasskeysNewToday(String email, int count) {
        hasPasskeys(email, count);
        OffsetDateTime newest = jdbcClient.sql("""
                select max(created_at) from sign_in_method
                where method_type = 'Passkey' and user_account_id = (select id from user_account where email = :email)""")
                .param("email", email).query(OffsetDateTime.class).single();
        assertThat(newest.atZoneSameInstant(BRUSSELS).toLocalDate()).isEqualTo(LocalDate.now(BRUSSELS));
    }

    private Optional<Button> removeButton(String label) {
        return passkeyButton(label, "Verwijderen");
    }

    private Optional<Button> passkeyButton(String label, String choice) {
        BrowserlessUIContext window = window();
        return window.find(Div.class).withClassName("bok-passkey").all().stream()
                .filter(row -> row.getChildren().findFirst().map(span -> ((Span) span).getText()).orElse("")
                        .equals(label))
                .flatMap(row -> window.find(Button.class, row).withText(choice).all().stream())
                .findFirst();
    }

    private List<String> passkeyRows() {
        return window().find(Div.class).withClassName("bok-passkey").all().stream()
                .map(row -> String.join(" ", row.getChildren().filter(Span.class::isInstance)
                        .map(span -> ((Span) span).getText()).toList()))
                .toList();
    }

    // --- A9 ---

    @When("the Staff User changes the name to {string}")
    public void changeName(String name) {
        window().test(inView(TextField.class).withCaption("Naam").single()).setValue(name);
        click("Naam opslaan");
    }

    @When("the Staff User changes the name to nothing")
    public void changeNameToNothing() {
        changeName("");
    }

    @When("the Staff User changes the name to a name of {int} characters")
    public void changeNameOfLength(int length) {
        changeName("M" + "a".repeat(length - 1));
    }

    @Then("the name is marked with the message {string}")
    public void nameMarked(String message) {
        TextField name = inView(TextField.class).withCaption("Naam").single();
        assertThat(name.isInvalid()).isTrue();
        assertThat(name.getErrorMessage()).isEqualTo(message);
    }

    @Then("the name of {string} is {string}")
    public void nameIs(String email, String name) {
        assertThat(jdbcClient.sql("select name from user_account where email = :email").param("email", email)
                .query(String.class).single()).isEqualTo(name);
    }

    @Then("the name of {string} has {int} characters")
    public void nameHasLength(String email, int length) {
        assertThat(jdbcClient.sql("select name from user_account where email = :email").param("email", email)
                .query(String.class).single()).hasSize(length);
    }

    // --- A10, A12, A16, BR-005 ---

    @When("the Staff User changes the email address to {string}")
    public void changeEmail(String email) {
        window().test(inView(EmailField.class).withCaption("E-mailadres").single()).setValue(email);
        click("E-mailadres wijzigen");
        if (link == null) {
            link = confirmationLink(email).orElse(null);
        }
    }

    @When("the Staff User changes the email address to nothing")
    public void changeEmailToNothing() {
        changeEmail("");
    }

    @When("the Staff User changes the email address to an email address of {int} characters")
    public void changeEmailOfLength(int length) {
        String prefix = "mara@";
        String suffix = ".example.test";
        int room = length - prefix.length() - suffix.length();
        // domain labels of at most 60 characters, as an address the format allows
        StringBuilder labels = new StringBuilder("m".repeat(room % 61));
        for (int i = 0; i < room / 61; i++) {
            labels.append(labels.isEmpty() ? "m" : ".").append("m".repeat(60));
        }
        changeEmail(prefix + labels + suffix);
    }

    @Then("the password sign-in method of {string} has a Second Factor")
    public void hasSecondFactor(String email) {
        assertThat(storedSecondFactor(email)).isEqualTo(STORED_SECOND_FACTOR);
    }

    @Then("a confirmation link is sent to {string}")
    public void confirmationLinkSent(String email) {
        assertThat(confirmationLink(email)).as("confirmation link to " + email).isPresent();
    }

    @Then("no confirmation link is sent")
    public void noConfirmationLink() {
        assertThat(actor.sentEmails()).noneMatch(email -> email.getText().contains("http"));
    }

    @Then("the account shows that the address changes once the link is opened")
    public void accountShowsPending() {
        assertThat(notifications()).anyMatch(text -> text.contains("mara.nieuw@example.test"));
    }

    @Then("the new email address is marked with a message")
    public void emailMarked() {
        EmailField email = inView(EmailField.class).withCaption("E-mailadres").single();
        assertMarked(email.isInvalid(), email.getErrorMessage());
    }

    @Then("the new email address is marked with the message {string}")
    public void emailMarkedWith(String message) {
        EmailField email = inView(EmailField.class).withCaption("E-mailadres").single();
        assertThat(email.isInvalid()).isTrue();
        assertThat(email.getErrorMessage()).isEqualTo(message);
    }

    @Then("the email address of {string} is still {string}")
    public void emailIsStill(String email, String expected) {
        assertThat(jdbcClient.sql("select email from user_account where id = (select id from user_account where email = :email)")
                .param("email", email).query(String.class).single()).isEqualTo(expected);
    }

    @Then("the email address of the User Account is {string}")
    public void emailOfUserAccount(String email) {
        assertThat(jdbcClient.sql("select email from user_account where id = :id").param("id", MARA)
                .query(String.class).single()).isEqualTo(email);
    }

    @Then("the confirmation link of {string} is valid until exactly 24 hours after its email was handed over")
    public void validFor24Hours(String email) {
        Map<String, Object> request = jdbcClient.sql("""
                select requested_at, expires_at from email_change_request
                where user_account_id = (select id from user_account where email = :email) and used_at is null""")
                .param("email", email).query().singleRow();
        OffsetDateTime requestedAt = toOffsetDateTime(request.get("requested_at"));
        assertThat(toOffsetDateTime(request.get("expires_at"))).isEqualTo(requestedAt.plusHours(24));
        // handed over during the scenario, in whole seconds
        assertThat(requestedAt).isAfterOrEqualTo(scenarioStart.truncatedTo(ChronoUnit.SECONDS))
                .isBeforeOrEqualTo(OffsetDateTime.now());
    }

    // NFR-009: the email names the action needed and its deadline
    @Then("the confirmation email to {string} asks to confirm the new address and names the moment the link expires")
    public void confirmationEmailNamesDeadline(String newEmail) {
        OffsetDateTime expiresAt = toOffsetDateTime(jdbcClient.sql(
                "select expires_at from email_change_request where new_email = :email and used_at is null")
                .param("email", newEmail).query().singleValue());
        String text = actor.sentEmails().stream().filter(sent -> List.of(sent.getTo()).contains(newEmail))
                .findFirst().orElseThrow().getText();
        assertThat(text).contains("bevestig je nieuwe e-mailadres")
                .contains("geldig tot " + MOMENT_FORMAT.format(expiresAt.atZoneSameInstant(BRUSSELS)));
    }

    @Then("{string} has no open email change request")
    public void noOpenRequest(String email) {
        assertThat(jdbcClient.sql("""
                select count(*) from email_change_request
                where user_account_id = (select id from user_account where email = :email) and used_at is null""")
                .param("email", email).query(Integer.class).single()).isZero();
    }

    @Given("the email with the link was handed to the Email Service exactly 24 hours ago")
    public void handedOver24HoursAgo() {
        handedOverAgo(Duration.ofHours(24));
    }

    @Given("the email with the link was handed to the Email Service {int} hours, {int} minutes and {int} seconds ago")
    public void handedOverAgo(int hours, int minutes, int seconds) {
        handedOverAgo(Duration.ofHours(hours).plusMinutes(minutes).plusSeconds(seconds));
    }

    private void handedOverAgo(Duration ago) {
        OffsetDateTime requestedAt = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).minus(ago);
        jdbcClient.sql("""
                update email_change_request set requested_at = :requested, expires_at = :expires
                where user_account_id = :id and used_at is null""")
                .param("requested", requestedAt).param("expires", requestedAt.plusHours(24)).param("id", MARA)
                .update();
    }

    @Given("another User Account takes the address {string}")
    public void anotherTakesAddress(String email) {
        jdbcClient.sql("update user_account set email = :email where id = 900705").param("email", email).update();
    }

    @When("the Staff User opens the confirmation link")
    public void openLink() {
        window().getUI().navigate(path(link));
    }

    @When("the confirmation link is opened in a browser that is not signed in")
    public void openLinkSignedOut() {
        signIn.openWindow().getUI().navigate(path(link));
    }

    @When("the Staff User signs in there as {string}")
    public void signInThere(String email) {
        window();
        signIn.signInHere(email, TEST_PASSWORD);
        signIn.enterCode(SignInSteps.code(SECOND_FACTOR_SECRET, 0));
    }

    @Then("the screen shows why the link changes nothing")
    public void showsWhy() {
        BrowserlessUIContext window = window();
        assertThat(window.find(ConfirmEmailChangeView.class).exists()).isTrue();
        assertThat(window.find(Paragraph.class).id("email-change-result").getText()).isNotBlank()
                .doesNotContain("mara.nieuw@example.test");
    }

    private Optional<String> confirmationLink(String email) {
        return actor.sentEmails().stream()
                .filter(sent -> List.of(sent.getTo()).contains(email))
                .map(sent -> Pattern.compile("https?://\\S+").matcher(sent.getText()))
                .filter(Matcher::find)
                .map(Matcher::group)
                .findFirst();
    }

    private static String path(String link) {
        assertThat(link).as("the confirmation link").isNotNull();
        return URI.create(link).getPath().substring(1);
    }

    // --- BR-002, A11 ---

    @Then("no confirmation with a sign-in method is asked for")
    public void noConfirmationAsked() {
        assertThat(openDialog()).isEmpty();
    }

    @Then("a confirmation with a sign-in method is asked for")
    public void confirmationAsked() {
        assertThat(openDialog()).isPresent();
    }

    @Then("a confirmation with a Passkey is asked for, not with a password")
    public void passkeyConfirmationAsked() {
        Dialog dialog = openDialog().orElseThrow();
        assertThat(window().find(Button.class, dialog).withText("Bevestigen met een passkey").exists()).isTrue();
        assertThat(window().find(PasswordField.class, dialog).exists()).isFalse();
    }

    @When("the Staff User confirms with the password and its code")
    public void confirmWithPassword() {
        confirm(TEST_PASSWORD, SignInSteps.code(SECOND_FACTOR_SECRET, 0));
    }

    @When("the Staff User confirms with the password alone")
    public void confirmWithPasswordAlone() {
        confirm(TEST_PASSWORD, null);
    }

    @When("the Staff User confirms with a wrong password and its code")
    public void confirmWithWrongPassword() {
        confirm("Verkeerd-2027!", SignInSteps.code(SECOND_FACTOR_SECRET, 0));
    }

    @When("the Staff User confirms with the password and a wrong code")
    public void confirmWithWrongCode() {
        confirm(TEST_PASSWORD, SignInSteps.code(SECOND_FACTOR_SECRET, 20));
    }

    @When("the Staff User confirms with the Passkey on this device")
    public void confirmWithPasskey() {
        Dialog dialog = openDialog().orElseThrow();
        window().test(window().find(Button.class, dialog).withText("Bevestigen met een passkey").single()).click();
    }

    @When("the Staff User does not confirm")
    public void doesNotConfirm() {
        Dialog dialog = openDialog().orElseThrow();
        dialog.close();
    }

    private void confirm(String password, String code) {
        BrowserlessUIContext window = window();
        Dialog dialog = openDialog().orElseThrow();
        window.test(window.find(PasswordField.class, dialog).single()).setValue(password);
        // a password without a Second Factor is confirmed without a code field
        if (code == null) {
            assertThat(window.find(TextField.class, dialog).withCaption("Verificatiecode").exists()).isFalse();
        }
        else {
            window.test(window.find(TextField.class, dialog).withCaption("Verificatiecode").single()).setValue(code);
        }
        window.test(window.find(Button.class, dialog).withText("Bevestigen").single()).click();
    }

    @Then("the confirmation marks the password with the message {string}")
    public void confirmationMarksPassword(String message) {
        PasswordField field = window().find(PasswordField.class, openDialog().orElseThrow()).single();
        assertThat(field.isInvalid()).isTrue();
        assertThat(field.getErrorMessage()).isEqualTo(message);
    }

    private Optional<Dialog> openDialog() {
        return window().find(Dialog.class).all().stream().filter(Dialog::isOpened).findFirst();
    }

    // --- the Security Audit Log and the change notification ---

    @Then("the Security Audit Log records the event {string} of {string}")
    public void auditRecords(String event, String email) {
        assertThat(auditCount(event, email)).isEqualTo(1);
    }

    @Then("the Security Audit Log records the event {string} of {string} once")
    public void auditRecordsOnce(String event, String email) {
        assertThat(auditCount(event, email)).isEqualTo(1);
    }

    @Then("the Security Audit Log records no event {string} of {string}")
    public void auditRecordsNone(String event, String email) {
        assertThat(auditCount(event, email)).isZero();
    }

    private int auditCount(String event, String email) {
        return jdbcClient.sql("""
                select count(*) from security_audit_log_entry
                where event_type = :event and occurred_at >= :since
                  and user_account_id = (select id from user_account where email = :email)
                  and actor_id = user_account_id""")
                .param("event", event).param("since", scenarioStart).param("email", email)
                .query(Integer.class).single();
    }

    @Then("a change notification is sent to {string} that names the change {string}, the moment, the device {string} and {string}")
    public void changeNotificationSent(String email, String change, String device, String whatToDo) {
        List<SimpleMailMessage> notifications = changeNotifications(email);
        assertThat(notifications).as("change notifications to " + email).hasSize(1);
        String text = notifications.getFirst().getText();
        // UC-048 BR-003: it names what changed (OQ-189: the wording is left to the implementation)
        assertThat(text).containsIgnoringCase(change).contains(device).contains(whatToDo);
        Matcher moment = MOMENT.matcher(text);
        assertThat(moment.find()).as("the moment of the change").isTrue();
        OffsetDateTime changedAt = LocalDateTime.parse(moment.group(), MOMENT_FORMAT).atZone(BRUSSELS)
                .toOffsetDateTime();
        assertThat(changedAt).isAfterOrEqualTo(scenarioStart.truncatedTo(ChronoUnit.SECONDS))
                .isBeforeOrEqualTo(OffsetDateTime.now());
    }

    @Then("no change notification is sent")
    public void noChangeNotification() {
        assertThat(actor.sentEmails()).allMatch(email -> SIGN_IN_NOTIFICATION_SUBJECT.equals(email.getSubject())
                || BLOCK_REPORT_SUBJECT.equals(email.getSubject()));
    }

    @Then("no change notification is sent to {string}")
    public void noChangeNotificationTo(String email) {
        assertThat(changeNotifications(email)).isEmpty();
    }

    // every email to the address but the sign-in notification of UC-011 and the confirmation link of A10
    private List<SimpleMailMessage> changeNotifications(String email) {
        return actor.sentEmails().stream()
                .filter(sent -> List.of(sent.getTo()).contains(email))
                .filter(sent -> !SIGN_IN_NOTIFICATION_SUBJECT.equals(sent.getSubject()))
                .filter(sent -> !sent.getText().contains("http"))
                .toList();
    }

    // --- helpers ---

    private BrowserlessUIContext window() {
        return signIn.window();
    }

    private <T extends Component> com.vaadin.browserless.ComponentQuery<T> inView(Class<T> type) {
        BrowserlessUIContext window = window();
        return window.find(type, window.find(ManageOwnUserAccountView.class).single());
    }

    private List<String> notifications() {
        BrowserlessUIContext window = window();
        return window.find(Notification.class).all().stream().map(n -> window.test(n).getText()).toList();
    }

    private void click(String text) {
        BrowserlessUIContext window = window();
        window.test(inView(Button.class).withText(text).single()).click();
    }

    private static OffsetDateTime toOffsetDateTime(Object value) {
        return value instanceof OffsetDateTime offset ? offset
                : ((java.sql.Timestamp) value).toInstant().atOffset(java.time.ZoneOffset.UTC);
    }
}
