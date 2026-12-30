package dev.casteels.baropkamp.usecase.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.HasLabel;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import dev.casteels.baropkamp.booking.ui.ActivityRegistrationRequestView;
import dev.casteels.baropkamp.booking.ui.ConfirmActivityRegistrationRequestView;
import dev.casteels.baropkamp.booking.ui.SubmitActivityRegistrationRequestInApplicationView;
import dev.casteels.baropkamp.usecase.ActorSteps;
import dev.casteels.baropkamp.usecase.account.SignInSteps;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.SimpleMailMessage;

/**
 * Steps of UC-001 Submit Activity Registration Request
 * ({@code features/UC-001-submit-activity-registration-request.feature}).
 */
public class SubmitActivityRegistrationRequestSteps {

    private static final ZoneId PLATFORM_ZONE = ZoneId.of("Europe/Brussels");
    private static final Pattern LINK = Pattern.compile("https?://\\S+/activity-registration-request/confirm/(\\S+)");

    private final ActorSteps actor;
    private final SignInSteps signIn;
    private final JdbcClient jdbcClient;

    private final Set<String> enteredEmails = new LinkedHashSet<>();
    private String activityName = "Zomerkamp Scouts";
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    private String location = "Kampterrein De Hoge Rielen";
    private String proposedSupervisorName = "Sofie Scout";
    private String contactEmail = "sofie.scout@example.test";
    private String confirmationToken;
    private OffsetDateTime confirmedAt;

    private boolean inApplication;

    public SubmitActivityRegistrationRequestSteps(ActorSteps actor, SignInSteps signIn, JdbcClient jdbcClient) {
        this.actor = actor;
        this.signIn = signIn;
        this.jdbcClient = jdbcClient;
        plannedStartDate = today().plusDays(30);
        plannedEndDate = today().plusDays(35);
    }

    @After
    public void removeSubmittedRequests() {
        for (String email : enteredEmails) {
            jdbcClient.sql("delete from activity_registration_request where lower(contact_email) = lower(:email)"
                    + " and id < 900000").param("email", email).update();
        }
    }

    // --- A1: in the operational application ---

    @When("the Staff User opens the request form in the application")
    public void openFormInApplication() {
        inApplication = true;
        openForm();
    }

    @Then("the proposed Supervisor is {string} and the contact email address is {string}")
    public void prefilled(String name, String email) {
        assertThat(field(TextField.class, "Voorgestelde verantwoordelijke").getValue()).isEqualTo(name);
        assertThat(field(EmailField.class, "E-mailadres voor contact").getValue()).isEqualTo(email);
    }

    @When("the Staff User submits an Activity Registration Request in the application with contact email address {string}")
    public void submitInApplication(String email) {
        inApplication = true;
        contactEmail = email;
        submit();
    }

    @When("the Staff User submits an Activity Registration Request in the application without an activity name")
    public void submitInApplicationWithoutName() {
        inApplication = true;
        activityName = "";
        submit();
    }

    @Then("the Staff User sees {string}")
    public void staffUserSees(String message) {
        requesterSees(message);
    }

    @Then("the Activity Registration Request is pending, submitted in the application by {string}, without a confirmation link")
    public void pendingInApplication(String requesterEmail) {
        assertThat(requestInApplication()).isEqualTo("Pending|Application|" + requesterEmail + "|true");
    }

    @Then("the Activity Registration Request is unconfirmed, submitted in the application by {string}, with a confirmation link")
    public void unconfirmedInApplication(String requesterEmail) {
        assertThat(requestInApplication()).isEqualTo("Unconfirmed|Application|" + requesterEmail + "|false");
    }

    private String requestInApplication() {
        return jdbcClient.sql("""
                select r.status || '|' || r.source || '|' || u.email || '|' || (r.confirmation_token_hash is null)
                from activity_registration_request r join user_account u on u.id = r.requester_id
                where r.contact_email = :email and r.id < 900000""")
                .param("email", contactEmail).query(String.class).single();
    }

    // --- Given ---

    @Given("{string} has {int} unconfirmed Activity Registration Requests whose link has not expired")
    public void hasUnconfirmedRequests(String email, int count) {
        assertThat(countRequests(email, "Unconfirmed", "confirmation_sent_at > now() - interval '7 days'"))
                .isEqualTo(count);
    }

    @Given("{string} has {int} unconfirmed Activity Registration Request(s) whose link has expired")
    public void hasExpiredRequests(String email, int count) {
        assertThat(countRequests(email, "Unconfirmed", "confirmation_sent_at <= now() - interval '7 days'"))
                .isEqualTo(count);
    }

    @Given("{string} has {int} pending Activity Registration Request(s)")
    public void hasPendingRequests(String email, int count) {
        assertThat(countRequests(email, "Pending", "true")).isEqualTo(count);
    }

    @Given("the confirmation link was handed to the Email Service {int} days, {int} hours and {int} minutes ago")
    public void confirmationLinkSentAgo(int days, int hours, int minutes) {
        ageConfirmationLink("" + days + " days " + hours + " hours " + minutes + " minutes");
    }

    @Given("the confirmation link was handed to the Email Service {int} days and {int} second(s) ago")
    public void confirmationLinkSentAgoSeconds(int days, int seconds) {
        ageConfirmationLink("" + days + " days " + seconds + " seconds");
    }

    // --- When ---

    @When("the Requester submits an Activity Registration Request with contact email address {string}")
    public void submitWithContactEmail(String email) {
        contactEmail = email;
        submit();
    }

    @When("the Requester submits an Activity Registration Request that starts {int} days from today and ends {int} days from today")
    public void submitWithDates(int startDays, int endDays) {
        plannedStartDate = today().plusDays(startDays);
        plannedEndDate = today().plusDays(endDays);
        submit();
    }

    @When("the Requester submits an Activity Registration Request that starts yesterday")
    public void submitStartingYesterday() {
        plannedStartDate = today().minusDays(1);
        plannedEndDate = today().plusDays(2);
        submit();
    }

    @When("the Requester submits an Activity Registration Request that starts and ends today")
    public void submitStartingToday() {
        plannedStartDate = today();
        plannedEndDate = today();
        submit();
    }

    @When("the Requester submits an Activity Registration Request with an activity name of {int} characters")
    public void submitWithActivityNameLength(int length) {
        activityName = "A".repeat(length);
        submit();
    }

    @When("the Requester submits an Activity Registration Request with a location of {int} characters")
    public void submitWithLocationLength(int length) {
        location = "L".repeat(length);
        submit();
    }

    @When("the Requester submits an Activity Registration Request with a proposed Supervisor name of {int} characters")
    public void submitWithSupervisorLength(int length) {
        proposedSupervisorName = "S".repeat(length);
        submit();
    }

    @When("the Requester submits an Activity Registration Request with a contact email address of {int} characters")
    public void submitWithEmailLength(int length) {
        contactEmail = emailAddressOfLength(length);
        submit();
    }

    @When("the Requester submits an Activity Registration Request without any details")
    public void submitEmpty() {
        BrowserlessUIContext window = openForm();
        window.test(window.find(Button.class).withText("Aanvraag indienen").single()).click();
    }

    @When("the Requester opens the confirmation link")
    public void openConfirmationLink() {
        if (confirmationToken == null) {
            confirmationToken = tokenFromEmail();
        }
        window().navigate(ConfirmActivityRegistrationRequestView.class, confirmationToken);
    }

    @When("the Requester opens the confirmation link again")
    public void openConfirmationLinkAgain() {
        confirmedAt = requestColumn("confirmed_at", OffsetDateTime.class);
        openConfirmationLink();
    }

    @When("the Requester opens a confirmation link that belongs to no request")
    public void openUnknownLink() {
        window().navigate(ConfirmActivityRegistrationRequestView.class, "no-such-confirmation-link");
    }

    // --- Then ---

    @Then("the form is shown under the text {string}")
    public void formIntro(String text) {
        assertThat(openForm().find(Paragraph.class).withText(text).exists()).isTrue();
    }

    @Then("the form asks for exactly {string}")
    public void formAsksFor(String labels) {
        BrowserlessUIContext window = openForm();
        List<String> shown = window.find(FormLayout.class).single().getChildren()
                .map(component -> ((HasLabel) component).getLabel()).toList();
        assertThat(String.join(", ", shown)).isEqualTo(labels);
    }

    @Then("the Requester sees {string}")
    public void requesterSees(String message) {
        BrowserlessUIContext window = window();
        if (window.find(ConfirmActivityRegistrationRequestView.class).exists()) {
            // the page opened from the link states its outcome
            assertThat(window.find(Paragraph.class).id("confirm-activity-registration-request-result").getText())
                    .isEqualTo(message);
            return;
        }
        // the outcome of submitting the form is the newest toast
        assertThat(window.find(Notification.class).all().stream().map(n -> window.test(n).getText()).toList())
                .last().isEqualTo(message);
    }

    @Then("the Activity Registration Request of {string} is stored as unconfirmed")
    public void storedAsUnconfirmed(String email) {
        assertThat(jdbcClient.sql("""
                select status || '|' || source || '|' || activity_name || '|' || location || '|'
                       || proposed_supervisor_name || '|' || planned_start_date || '|' || planned_end_date
                from activity_registration_request where contact_email = :email and id < 900000""")
                .param("email", email).query(String.class).single())
                .isEqualTo("Unconfirmed|Public|" + activityName + "|" + location + "|" + proposedSupervisorName
                        + "|" + plannedStartDate + "|" + plannedEndDate);
    }

    @Then("it is not in the review queue")
    public void notInReviewQueue() {
        assertThat(requestColumn("status", String.class)).isNotEqualTo("Pending");
    }

    @Then("the Activity Registration Request is pending with the moment of the confirmation recorded")
    public void requestIsPending() {
        assertThat(requestColumn("status", String.class)).isEqualTo("Pending");
        assertThat(requestColumn("confirmed_at", OffsetDateTime.class)).isNotNull();
    }

    @Then("the Activity Registration Request is still pending with the moment of the first confirmation")
    public void requestStillPending() {
        assertThat(requestColumn("status", String.class)).isEqualTo("Pending");
        assertThat(requestColumn("confirmed_at", OffsetDateTime.class)).isEqualTo(confirmedAt);
    }

    @Then("the Activity Registration Request is still unconfirmed")
    public void requestStillUnconfirmed() {
        assertThat(requestColumn("status", String.class)).isEqualTo("Unconfirmed");
        assertThat(requestColumn("confirmed_at", OffsetDateTime.class)).isNull();
    }

    @Then("the confirmation link expires exactly {int} days after it was handed to the Email Service")
    public void linkExpiry(int days) {
        // BR-003: the hand-over moment is stored in whole seconds; the email states it plus 7 days
        OffsetDateTime sentAt = requestColumn("confirmation_sent_at", OffsetDateTime.class);
        assertThat(sentAt.getNano()).isZero();
        assertThat(sentEmail().getText()).contains("geldig tot " + moment(sentAt.plusDays(days)) + ":");
    }

    @Then("a confirmation email is sent to {string} with the subject {string}")
    public void confirmationEmailSent(String email, String subject) {
        SimpleMailMessage sent = sentEmail();
        assertThat(sent.getTo()).containsExactly(email);
        assertThat(sent.getSubject()).isEqualTo(subject);
    }

    @Then("the confirmation email reads {string}")
    public void confirmationEmailReads(String text) {
        OffsetDateTime sentAt = requestColumn("confirmation_sent_at", OffsetDateTime.class);
        String[] parts = text.replace("<activiteit>", activityName).replace("<moment>", moment(sentAt.plusDays(7)))
                .split("<link>", -1);
        String body = sentEmail().getText();
        assertThat(body).startsWith(parts[0]).endsWith(parts[1]);
        String link = body.substring(parts[0].length(), body.length() - parts[1].length());
        Matcher matcher = LINK.matcher(link);
        assertThat(matcher.matches()).as("a confirmation link: " + link).isTrue();
        // the link is the single-use link of the stored request
        assertThat(requestColumn("confirmation_token_hash", String.class)).isEqualTo(sha256(matcher.group(1)));
    }

    @Then("every detail is refused with the message {string}")
    public void everyDetailRefused(String message) {
        BrowserlessUIContext window = window();
        window.find(FormLayout.class).single().getChildren().forEach(component -> {
            assertThat(((HasValidation) component).isInvalid()).as(((HasLabel) component).getLabel()).isTrue();
            assertThat(((HasValidation) component).getErrorMessage()).as(((HasLabel) component).getLabel())
                    .isEqualTo(message);
        });
    }

    @Then("the detail {string} is refused with the message {string}")
    public void detailRefused(String label, String message) {
        HasValidation field = field(label);
        assertThat(field.isInvalid()).isTrue();
        assertThat(field.getErrorMessage()).isEqualTo(message);
    }

    @Then("no Activity Registration Request is stored for that contact email address")
    public void nothingStored() {
        assertThat(countRequests(contactEmail, null, "id < 900000")).isZero();
    }

    @Then("an Activity Registration Request is stored for that contact email address")
    public void oneStored() {
        assertThat(countRequests(contactEmail, "Unconfirmed", "id < 900000")).isEqualTo(1);
    }

    @Then("no confirmation email is sent")
    public void noConfirmationEmail() {
        assertThat(confirmationEmails()).isEmpty();
    }

    @Then("a confirmation email is sent")
    public void aConfirmationEmail() {
        assertThat(sentEmail().getTo()).containsExactly(contactEmail);
    }

    @Then("{string} still has {int} unconfirmed Activity Registration Requests")
    public void stillHasUnconfirmed(String email, int count) {
        assertThat(countRequests(email, "Unconfirmed", "true")).isEqualTo(count);
    }

    // --- helpers ---

    private BrowserlessUIContext openForm() {
        BrowserlessUIContext window = window();
        if (inApplication) {
            window.navigate(SubmitActivityRegistrationRequestInApplicationView.class);
        }
        else {
            window.navigate(ActivityRegistrationRequestView.class);
        }
        return window;
    }

    /** The window of the Requester on the public website, or of the signed-in Staff User in the application (A1). */
    private BrowserlessUIContext window() {
        return inApplication ? signIn.window() : actor.window();
    }

    private void submit() {
        enteredEmails.add(contactEmail);
        BrowserlessUIContext window = openForm();
        window.test(field(TextField.class, "Naam van de activiteit")).setValue(activityName);
        window.test(field(DatePicker.class, "Geplande startdatum")).setValue(plannedStartDate);
        window.test(field(DatePicker.class, "Geplande einddatum")).setValue(plannedEndDate);
        window.test(field(TextField.class, "Locatie")).setValue(location);
        window.test(field(TextField.class, "Voorgestelde verantwoordelijke")).setValue(proposedSupervisorName);
        window.test(field(EmailField.class, "E-mailadres voor contact")).setValue(contactEmail);
        window.test(window.find(Button.class).withText("Aanvraag indienen").single()).click();
    }

    private <T extends com.vaadin.flow.component.Component> T field(Class<T> type, String label) {
        return window().find(type).withCaption(label).single();
    }

    private HasValidation field(String label) {
        return (HasValidation) window().find(FormLayout.class).single().getChildren()
                .filter(component -> label.equals(((HasLabel) component).getLabel()))
                .findFirst().orElseThrow();
    }

    private void ageConfirmationLink(String interval) {
        jdbcClient.sql("update activity_registration_request set confirmation_sent_at = date_trunc('second', now())"
                + " - cast(:age as interval) where contact_email = :email and id < 900000")
                .param("age", interval).param("email", contactEmail).update();
    }

    private <T> T requestColumn(String column, Class<T> type) {
        return jdbcClient.sql("select " + column
                + " from activity_registration_request where contact_email = :email and id < 900000")
                .param("email", contactEmail).query((rs, row) -> rs.getObject(1, type)).list().getFirst();
    }

    private int countRequests(String email, String status, String condition) {
        return jdbcClient.sql("select count(*) from activity_registration_request"
                + " where lower(contact_email) = lower(:email) and (cast(:status as varchar) is null or status = cast(:status as varchar)) and "
                + condition).param("email", email).param("status", status).query(Integer.class).single();
    }

    private String tokenFromEmail() {
        Matcher matcher = Pattern.compile("/activity-registration-request/confirm/(\\S+)").matcher(sentEmail().getText());
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }

    private SimpleMailMessage sentEmail() {
        assertThat(confirmationEmails()).hasSize(1);
        return confirmationEmails().getFirst();
    }

    /** The confirmation emails sent; a sign-in in A1 may send an email of its own (UC-011). */
    private List<SimpleMailMessage> confirmationEmails() {
        return actor.sentEmails().stream()
                .filter(mail -> "Bevestig je aanvraag bij Bar op Kamp".equals(mail.getSubject())).toList();
    }

    private static LocalDate today() {
        return LocalDate.now(PLATFORM_ZONE);
    }

    private static String moment(OffsetDateTime at) {
        return DateTimeFormatter.ofPattern("d MMMM yyyy 'om' HH:mm:ss '(Europe/Brussels)'", Locale.of("nl"))
                .format(at.atZoneSameInstant(PLATFORM_ZONE));
    }

    private static String sha256(String token) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        }
        catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** A valid email address of exactly the given length, with labels of at most 60 characters. */
    private static String emailAddressOfLength(int length) {
        String prefix = "sofie@";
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
