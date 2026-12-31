package dev.casteels.baropkamp.usecase.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextArea;
import dev.casteels.baropkamp.booking.PendingActivityRegistrationRequest;
import dev.casteels.baropkamp.booking.ui.DecideActivityRegistrationRequestsView;
import dev.casteels.baropkamp.usecase.ActorSteps;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.MimeMessagePreparator;

/**
 * Steps of UC-002 Decide Activity Registration Request
 * ({@code features/UC-002-decide-activity-registration-request.feature}).
 */
public class DecideActivityRegistrationRequestSteps {

    /** The pending requests of the test data, which a scenario may decide; they are put back to pending. */
    private static final Set<Long> PENDING_TEST_REQUESTS = Set.of(900411L, 900412L, 900414L, 900415L);

    private final ActorSteps actor;
    private final JdbcClient jdbcClient;
    private final OffsetDateTime scenarioStart = OffsetDateTime.now().minusSeconds(1);
    private final Set<Long> decidedRequests = new LinkedHashSet<>();
    private final List<Long> hiddenPendingRequests = new ArrayList<>();
    private SimpleMailMessage lastEmail;
    private String lastExplanation;

    public DecideActivityRegistrationRequestSteps(ActorSteps actor, JdbcClient jdbcClient) {
        this.actor = actor;
        this.jdbcClient = jdbcClient;
    }

    @After
    public void putDecidedRequestsBack() {
        for (long id : decidedRequests) {
            if (!PENDING_TEST_REQUESTS.contains(id)) {
                continue;
            }
            jdbcClient.sql("delete from notification where notification_type = 'Registration Decision'"
                    + " and created_at >= :start").param("start", scenarioStart).update();
            jdbcClient.sql("delete from activity where registration_request_id = :id").param("id", id).update();
            jdbcClient.sql("update activity_registration_request set status = 'Pending', decided_at = null,"
                    + " decided_by_id = null, decision_explanation = null where id = :id").param("id", id).update();
        }
        if (!hiddenPendingRequests.isEmpty()) {
            jdbcClient.sql("update activity_registration_request set status = 'Pending' where id in (:ids)")
                    .param("ids", hiddenPendingRequests).update();
        }
    }

    @Given("no Activity Registration Request is pending")
    public void noRequestIsPending() {
        hiddenPendingRequests.addAll(jdbcClient.sql("select id from activity_registration_request"
                + " where status = 'Pending'").query(Long.class).list());
        jdbcClient.sql("update activity_registration_request set status = 'Unconfirmed' where status = 'Pending'")
                .update();
    }

    @When("the Platform Host opens the list of pending Activity Registration Requests")
    public void openList() {
        actor.window().navigate(DecideActivityRegistrationRequestsView.class);
    }

    @When("they open the list of pending Activity Registration Requests")
    public void theyOpenList() {
        actor.window().getUI().navigate("activity-registration-requests");
    }

    @When("the Platform Host selects the request {string}")
    @Given("the Platform Host has selected the request {string}")
    public void selectRequest(String activityName) {
        openList();
        Grid<PendingActivityRegistrationRequest> grid = grid();
        int row = rowOf(activityName);
        assertThat(row).as("the request is listed").isNotNegative();
        actor.window().test(grid).select(row);
    }

    @When("the Platform Host approves the request {string} with the explanation {string}")
    public void approve(String activityName, String explanation) {
        selectRequest(activityName);
        approveSelected(explanation);
    }

    @When("the Platform Host rejects the request {string} with the explanation {string}")
    public void reject(String activityName, String explanation) {
        selectRequest(activityName);
        decideSelected(explanation, "reject-request");
    }

    @When("the Platform Host rejects the request {string} with an explanation of {int} characters")
    public void rejectWithLength(String activityName, int length) {
        reject(activityName, "T".repeat(length));
    }

    @When("the Platform Host approves the request {string} with an explanation of {int} characters")
    public void approveWithLength(String activityName, int length) {
        approve(activityName, "T".repeat(length));
    }

    // BR-004: the notification is the sentence, then "Toelichting: " and the explanation
    @When("the Platform Host approves the request {string} with an explanation that makes the notification {int} characters")
    public void approveWithNotificationLength(String activityName, int length) {
        String sentence = "De Platform Host heeft je aanvraag voor de activiteit " + activityName
                + " goedgekeurd. Je hoeft niets te doen. Toelichting: ";
        approve(activityName, "T".repeat(length - sentence.length()));
    }

    @When("the Platform Host approves the selected request with the explanation {string}")
    public void approveSelected(String explanation) {
        decideSelected(explanation, "approve-request");
    }

    private void decideSelected(String explanation, String choice) {
        BrowserlessUIContext window = actor.window();
        decidedRequests.addAll(PENDING_TEST_REQUESTS);
        lastExplanation = explanation;
        TextArea field = window.find(TextArea.class).id("decision-explanation");
        if (explanation.length() > field.getMaxLength()) {
            // A2: the browser stops at the limit, a client that ignores it does not; the System still refuses
            field.setValue(explanation);
        }
        else {
            window.test(field).setValue(explanation);
        }
        window.test(window.find(Button.class).id(choice)).click();
    }

    @Given("{string} has meanwhile rejected the request {string} with the explanation {string}")
    public void rejectedMeanwhile(String platformHostEmail, String activityName, String explanation) {
        long id = requestId(activityName);
        decidedRequests.add(id);
        jdbcClient.sql("update activity_registration_request set status = 'Rejected', decided_at = now(),"
                + " decided_by_id = (select id from user_account where email = :host),"
                + " decision_explanation = :explanation where id = :id")
                .param("host", platformHostEmail).param("explanation", explanation).param("id", id).update();
    }

    @Given("{string} is the email address of a User Account")
    public void isUserAccountEmail(String email) {
        assertThat(jdbcClient.sql("select count(*) from user_account where email = :email").param("email", email)
                .query(Integer.class).single()).isOne();
    }

    @Given("the Requester of the request {string} has a User Account that is Deleted")
    public void requesterIsDeleted(String activityName) {
        assertThat(jdbcClient.sql("select u.status from activity_registration_request r join user_account u"
                + " on u.id = r.requester_id where r.id = :id").param("id", requestId(activityName))
                .query(String.class).single()).isEqualTo("Deleted");
    }

    @Then("the page {string} is shown")
    public void pageShown(String title) {
        BrowserlessUIContext window = actor.window();
        assertThat(window.findInView(H1.class).single().getText()).isEqualTo(title);
        assertThat(window.find(DecideActivityRegistrationRequestsView.class).single().getPageTitle())
                .isEqualTo(title);
    }

    @Then("the list has the columns {string}, {string}, {string} and {string}")
    public void listColumns(String first, String second, String third, String fourth) {
        assertThat(grid().getColumns().stream().map(Grid.Column::getHeaderText))
                .containsExactly(first, second, third, fourth);
    }

    @Then("the list shows {string} at {string}")
    public void listShowsLocation(String activityName, String location) {
        int row = rowOf(activityName);
        assertThat(row).as("the request is listed").isNotNegative();
        assertThat(actor.window().test(grid()).getCellText(row, 3)).isEqualTo(location);
    }

    @Then("the details show, in this sequence:")
    public void detailsShowLabelled(DataTable table) {
        assertThat(detailFields()).containsExactlyEntriesOf(table.asMap());
    }

    @Then("the details are followed by the explanation {string} and the choices {string} and {string}")
    public void explanationAndChoices(String label, String approve, String reject) {
        BrowserlessUIContext window = actor.window();
        TextArea explanation = window.find(TextArea.class).id("decision-explanation");
        Button approveButton = window.find(Button.class).id("approve-request");
        Button rejectButton = window.find(Button.class).id("reject-request");
        assertThat(explanation.getLabel()).isEqualTo(label);
        assertThat(approveButton.getText()).isEqualTo(approve);
        assertThat(rejectButton.getText()).isEqualTo(reject);
        // below the details: in the details card, the fields come first, then the explanation, then the choices
        Component card = explanation.getParent().orElseThrow();
        List<Component> parts = card.getChildren().toList();
        List<Div> fields = window.findInView(Div.class).all().stream().filter(div -> div.hasClassName("bok-field"))
                .toList();
        int lastField = parts.indexOf(partOf(card, fields.getLast()));
        int explanationAt = parts.indexOf(explanation);
        assertThat(lastField).as("the details are in the card").isNotNegative();
        assertThat(explanationAt).as("the explanation follows the details").isGreaterThan(lastField);
        assertThat(parts.indexOf(partOf(card, approveButton))).as("the choices follow the explanation")
                .isGreaterThan(explanationAt);
        assertThat(partOf(card, rejectButton)).isSameAs(partOf(card, approveButton));
    }

    /** The child of the card that holds the component. */
    private static Component partOf(Component card, Component component) {
        Component part = component;
        while (part.getParent().filter(parent -> parent != card).isPresent()) {
            part = part.getParent().orElseThrow();
        }
        return part;
    }

    /** The details of the selected request: each label with the value under it. */
    private Map<String, String> detailFields() {
        Map<String, String> fields = new LinkedHashMap<>();
        actor.window().findInView(Div.class).all().stream().filter(div -> div.hasClassName("bok-field"))
                .forEach(field -> {
                    List<Component> parts = field.getChildren().toList();
                    fields.put(((Span) parts.get(0)).getText(),
                            ((Span) parts.get(1).getChildren().findFirst().orElseThrow()).getText());
                });
        return fields;
    }

    @Then("the list shows {string}, submitted on {string}")
    public void listHolds(String activityName, String submittedOn) {
        int row = rowOf(activityName);
        assertThat(row).as("the request is listed").isNotNegative();
        assertThat(actor.window().test(grid()).getCellText(row, 0)).isEqualTo(submittedOn);
    }

    @Then("the list shows {string} for the period {string}")
    public void listHoldsPeriod(String activityName, String period) {
        int row = rowOf(activityName);
        assertThat(row).as("the request is listed").isNotNegative();
        assertThat(actor.window().test(grid()).getCellText(row, 2)).isEqualTo(period);
    }

    @Then("the list does not show {string} or {string}")
    public void listDoesNotHold(String first, String second) {
        assertThat(rowOf(first)).isNegative();
        assertThat(rowOf(second)).isNegative();
    }

    @Then("the request {string} is no longer listed")
    public void noLongerListed(String activityName) {
        assertThat(rowOf(activityName)).isNegative();
    }

    @Then("the request {string} is approved with the explanation {string} by {string}")
    public void isApproved(String activityName, String explanation, String platformHostEmail) {
        assertThat(decision(activityName)).isEqualTo("Approved|" + explanation + "|" + platformHostEmail);
    }

    @Then("the request {string} is rejected with the explanation {string} by {string}")
    public void isRejected(String activityName, String explanation, String platformHostEmail) {
        assertThat(decision(activityName)).isEqualTo("Rejected|" + explanation + "|" + platformHostEmail);
    }

    @Then("the request {string} is rejected")
    public void isRejected(String activityName) {
        assertThat(status(activityName)).isEqualTo("Rejected");
    }

    @Then("the request {string} is still pending")
    public void isPending(String activityName) {
        assertThat(status(activityName)).isEqualTo("Pending");
    }

    @Then("an Activity {string} exists in status Preparation at {string} from {string} to {string}, created from the request")
    public void activityFromRequest(String name, String location, String start, String end) {
        assertThat(jdbcClient.sql("select a.status || '|' || a.location || '|' || a.planned_start_date || '|'"
                + " || a.planned_end_date || '|' || r.activity_name from activity a"
                + " join activity_registration_request r on r.id = a.registration_request_id where a.name = :name")
                .param("name", name).query(String.class).single())
                .isEqualTo("Preparation|" + location + "|" + start + "|" + end + "|" + name);
    }

    @Then("no Activity exists for the request {string}")
    public void noActivityForRequest(String activityName) {
        assertThat(jdbcClient.sql("select count(*) from activity where registration_request_id = :id")
                .param("id", requestId(activityName)).query(Integer.class).single()).isZero();
    }

    @Then("an email to {string} has the subject {string}")
    public void emailHasSubject(String address, String subject) {
        verify(actor.emailService(), atLeastOnce()).send(any(MimeMessagePreparator.class));
        lastEmail = actor.sentEmails().stream()
                .filter(message -> message.getTo() != null && List.of(message.getTo()).contains(address))
                .reduce((first, second) -> second).orElseThrow(() -> new AssertionError("no email to " + address));
        assertThat(lastEmail.getSubject()).isEqualTo(subject);
    }

    @Then("that email reads:")
    public void emailReads(String text) {
        assertThat(lastEmail.getText()).isEqualTo(text);
    }

    @Then("no email is sent")
    public void noEmailIsSent() {
        verify(actor.emailService(), never()).send(any(MimeMessagePreparator.class));
    }

    @Then("{string} has the acknowledgement-only notification {string}")
    public void hasNotification(String email, String message) {
        assertThat(jdbcClient.sql("select n.message || '|' || n.action_required || '|' || n.platform_level"
                + " from notification n join user_account u on u.id = n.recipient_id"
                + " where u.email = :email and n.notification_type = 'Registration Decision'"
                + " and n.created_at >= :start").param("email", email).param("start", scenarioStart)
                .query(String.class).single()).isEqualTo(message + "|false|false");
    }

    @Then("{string} has the acknowledgement-only notification {string} followed by the whole explanation")
    public void hasWholeNotification(String email, String sentence) {
        assertThat(sentence.length() + lastExplanation.length()).isEqualTo(500);
        hasNotification(email, sentence + lastExplanation);
    }

    // BR-004: shortened to 500 characters ending in "…"
    @Then("{string} has the acknowledgement-only notification {string} followed by the explanation, shortened to {int} characters ending in {string}")
    public void hasShortenedNotification(String email, String sentence, int length, String ending) {
        String whole = sentence + lastExplanation;
        assertThat(whole.length()).isGreaterThan(length);
        hasNotification(email, whole.substring(0, length - ending.length()) + ending);
    }

    @Then("no notification of the decision on {string} is added")
    public void noNotification(String activityName) {
        assertThat(jdbcClient.sql("select count(*) from notification where notification_type = 'Registration"
                + " Decision' and created_at >= :start and position(:name in message) > 0")
                .param("start", scenarioStart).param("name", activityName).query(Integer.class).single()).isZero();
    }

    @Then("the explanation is marked with {string}")
    public void explanationMarked(String message) {
        TextArea explanation = actor.window().find(TextArea.class).id("decision-explanation");
        assertThat(explanation.isInvalid()).as("marked").isTrue();
        assertThat(explanation.getErrorMessage()).isEqualTo(message);
    }

    @Then("the explanation takes at most {int} characters")
    public void explanationMaxLength(int length) {
        assertThat(actor.window().find(TextArea.class).id("decision-explanation").getMaxLength()).isEqualTo(length);
    }

    @Then("the message {string} is shown instead of the list")
    public void shownInsteadOfList(String message) {
        BrowserlessUIContext window = actor.window();
        Paragraph none = window.find(Paragraph.class).id("no-pending-requests");
        assertThat(none.isVisible()).isTrue();
        assertThat(none.getText()).isEqualTo(message);
        assertThat(window.find(Grid.class).exists()).as("the list").isFalse();
    }

    @Then("the pending requests are shown")
    public void requestsShown() {
        assertThat(actor.window().find(DecideActivityRegistrationRequestsView.class).exists()).isTrue();
    }

    @Then("the pending requests are not shown")
    public void requestsNotShown() {
        assertThat(actor.window().find(DecideActivityRegistrationRequestsView.class).exists()).isFalse();
    }

    @SuppressWarnings("unchecked")
    private Grid<PendingActivityRegistrationRequest> grid() {
        return actor.window().find(Grid.class).id("pending-requests");
    }

    private int rowOf(String activityName) {
        var tester = actor.window().test(grid());
        for (int row = 0; row < tester.size(); row++) {
            if (tester.getCellText(row, 1).equals(activityName)) {
                return row;
            }
        }
        return -1;
    }

    private long requestId(String activityName) {
        return jdbcClient.sql("select id from activity_registration_request where activity_name = :name")
                .param("name", activityName).query(Long.class).single();
    }

    private String status(String activityName) {
        return jdbcClient.sql("select status from activity_registration_request where id = :id")
                .param("id", requestId(activityName)).query(String.class).single();
    }

    private String decision(String activityName) {
        return jdbcClient.sql("select r.status || '|' || r.decision_explanation || '|' || u.email"
                + " from activity_registration_request r join user_account u on u.id = r.decided_by_id"
                + " where r.id = :id").param("id", requestId(activityName)).query(String.class).single();
    }
}
