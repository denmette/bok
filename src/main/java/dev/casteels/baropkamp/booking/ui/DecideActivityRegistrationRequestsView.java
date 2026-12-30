package dev.casteels.baropkamp.booking.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.Route;
import dev.casteels.baropkamp.Platform;
import dev.casteels.baropkamp.account.ui.MainLayout;
import dev.casteels.baropkamp.account.ui.SignedInPlatformHost;
import dev.casteels.baropkamp.activity.ui.AppointPrimarySupervisorView;
import dev.casteels.baropkamp.booking.ActivityRegistrationRequestService;
import dev.casteels.baropkamp.booking.PendingActivityRegistrationRequest;
import dev.casteels.baropkamp.booking.RegistrationDecision;
import dev.casteels.baropkamp.booking.RequestAlreadyDecidedException;
import dev.casteels.baropkamp.ui.Bok;
import jakarta.annotation.security.RolesAllowed;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * UC-002 Decide Activity Registration Request: the Platform Host approves or rejects a pending request with an
 * explanation the Requester receives.
 */
@Menu(title = "platform.activity-registration-requests", order = 1, icon = "vaadin:inbox")
@Route(value = "activity-registration-requests", layout = MainLayout.class)
@RolesAllowed("PLATFORM_HOST")
public class DecideActivityRegistrationRequestsView extends VerticalLayout implements HasDynamicTitle {

    static final int EXPLANATION_LENGTH = 1000;

    private final ActivityRegistrationRequestService service;
    private final SignedInPlatformHost signedInPlatformHost;

    private final Grid<PendingActivityRegistrationRequest> grid = new Grid<>();
    private final Paragraph none = new Paragraph();
    private final Div details = new Div();
    private final Paragraph result = new Paragraph();
    private final Button appoint = new Button();
    private UUID approvedActivityId;
    private final TextArea explanation = new TextArea();
    private final DateTimeFormatter dateFormat;

    public DecideActivityRegistrationRequestsView(ActivityRegistrationRequestService service,
            SignedInPlatformHost signedInPlatformHost) {
        this.service = service;
        this.signedInPlatformHost = signedInPlatformHost;
        dateFormat = DateTimeFormatter.ofPattern(getTranslation("decide-request.date"), Platform.LOCALE);

        // UC-002 step 2: every pending request with its submission date
        grid.setId("pending-requests");
        grid.addColumn(request -> format(request.submittedAt().atZoneSameInstant(Platform.ZONE).toLocalDate()))
                .setHeader(getTranslation("decide-request.submitted-at")).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(PendingActivityRegistrationRequest::activityName)
                .setHeader(getTranslation("decide-request.activity")).setPartNameGenerator(request -> "bok-strong");
        grid.addColumn(request -> period(request.plannedStartDate(), request.plannedEndDate()))
                .setHeader(getTranslation("decide-request.period")).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(PendingActivityRegistrationRequest::location)
                .setHeader(getTranslation("decide-request.location"));
        grid.setAllRowsVisible(true);
        // UC-002 step 3: the Platform Host selects a request
        grid.asSingleSelect().addValueChangeListener(event -> show(event.getValue()));

        none.setId("no-pending-requests");
        none.setText(getTranslation("decide-request.none"));
        result.setId("decision-result");
        result.setVisible(false);
        explanation.setId("decision-explanation");
        explanation.setLabel(getTranslation("decide-request.explanation"));
        explanation.setMaxLength(EXPLANATION_LENGTH);
        explanation.setWidthFull();

        setPadding(false);
        setSpacing(false);
        addClassName("bok-page");
        appoint.setText(getTranslation("platform.appoint-primary"));
        appoint.setId("appoint-new-activity");
        appoint.setVisible(false);
        appoint.addClickListener(event -> UI.getCurrent().navigate(AppointPrimarySupervisorView.class,
                approvedActivityId.toString()));
        add(new H1(getTranslation("decide-request.title")), result, appoint, none, Bok.card(grid), details);
        refresh();
    }

    private void refresh() {
        List<PendingActivityRegistrationRequest> pending = service.pending();
        grid.setItems(pending);
        // UC-002 A3: no request waits for a decision
        none.setVisible(pending.isEmpty());
        grid.getParent().ifPresent(card -> card.setVisible(!pending.isEmpty()));
        show(null);
    }

    // UC-002 step 4: the details of the request
    private void show(PendingActivityRegistrationRequest request) {
        details.removeAll();
        if (request == null) {
            return;
        }
        FormLayout fields = new FormLayout(
                field("activity-registration-request.activity-name", request.activityName()),
                field("activity-registration-request.location", request.location()),
                field("activity-registration-request.planned-start-date", format(request.plannedStartDate())),
                field("activity-registration-request.planned-end-date", format(request.plannedEndDate())),
                field("activity-registration-request.proposed-supervisor", request.proposedSupervisorName()),
                field("activity-registration-request.contact-email", request.contactEmail()),
                field("decide-request.submitted-at",
                        format(request.submittedAt().atZoneSameInstant(Platform.ZONE).toLocalDate())));
        explanation.clear();
        explanation.setInvalid(false);
        Button approve = new Button(getTranslation("decide-request.approve"), event -> decide(request, true));
        approve.setId("approve-request");
        approve.addThemeVariants(ButtonVariant.PRIMARY);
        Button reject = new Button(getTranslation("decide-request.reject"), event -> decide(request, false));
        reject.setId("reject-request");
        details.add(Bok.card(new H2(request.activityName()), fields, explanation, Bok.actions(approve, reject)));
    }

    private Div field(String labelKey, String value) {
        Span label = new Span(getTranslation(labelKey));
        label.addClassName("bok-field-label");
        Div field = new Div(label, new Div(new Span(value)));
        field.addClassName("bok-field");
        return field;
    }

    private void decide(PendingActivityRegistrationRequest request, boolean approve) {
        String text = explanation.getValue() == null ? "" : explanation.getValue().strip();
        // UC-002 BR-001, A2: no decision without an explanation
        if (text.isEmpty()) {
            explanation.setErrorMessage(getTranslation("decide-request.explanation-missing"));
            explanation.setInvalid(true);
            return;
        }
        if (text.length() > EXPLANATION_LENGTH) {
            explanation.setErrorMessage(getTranslation("decide-request.explanation-too-long"));
            explanation.setInvalid(true);
            return;
        }
        try {
            long platformHostId = signedInPlatformHost.id();
            RegistrationDecision decision = approve ? service.approve(request.id(), text, platformHostId)
                    : service.reject(request.id(), text, platformHostId);
            Notification.show(decision.approved()
                    ? getTranslation("decide-request.approved", decision.activityName())
                    : getTranslation("decide-request.rejected")).addThemeVariants(NotificationVariant.SUCCESS);
            // UC-002 A4: the decision stays when the email is not accepted, and the Platform Host is told
            show(result, decision.emailSent() ? ""
                    : getTranslation("decide-request.email-not-sent", decision.contactEmail()));
            // UC-002 step 8: the offer to appoint the Primary Supervisor of the new Activity (UC-004)
            if (decision.approved()) {
                approvedActivityId = decision.activityPublicId();
            }
            appoint.setVisible(decision.approved());
        }
        catch (RequestAlreadyDecidedException ex) {
            // UC-002 BR-003: an approved or rejected request cannot be decided again
            show(result, getTranslation("decide-request.already-decided"));
        }
        refresh();
    }

    private static void show(Paragraph message, String text) {
        message.setText(text);
        message.setVisible(!text.isEmpty());
    }

    private String period(LocalDate start, LocalDate end) {
        return getTranslation("decide-request.period-value", format(start), format(end));
    }

    private String format(LocalDate date) {
        return dateFormat.format(date);
    }

    @Override
    public String getPageTitle() {
        return getTranslation("decide-request.title");
    }
}
