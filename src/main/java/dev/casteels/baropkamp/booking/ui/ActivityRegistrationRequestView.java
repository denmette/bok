package dev.casteels.baropkamp.booking.ui;

import dev.casteels.baropkamp.ui.Bok;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.data.validator.StringLengthValidator;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import dev.casteels.baropkamp.booking.ActivityRegistrationRequestService;
import dev.casteels.baropkamp.booking.InvalidPlannedDatesException;
import dev.casteels.baropkamp.booking.SubmitActivityRegistrationRequest;
import dev.casteels.baropkamp.booking.SubmitOutcome;

/**
 * UC-001 Submit Activity Registration Request, on the public website.
 */
@Route("activity-registration-request")
@AnonymousAllowed
public class ActivityRegistrationRequestView extends VerticalLayout implements HasDynamicTitle {

    private final ActivityRegistrationRequestService service;

    private final TextField activityName = new TextField();
    private final DatePicker plannedStartDate = new DatePicker();
    private final DatePicker plannedEndDate = new DatePicker();
    private final TextField location = new TextField();
    private final TextField proposedSupervisorName = new TextField();
    private final EmailField contactEmail = new EmailField();
    private final Paragraph result = new Paragraph();
    private final Binder<SubmitActivityRegistrationRequest> binder =
            new Binder<>(SubmitActivityRegistrationRequest.class);

    public ActivityRegistrationRequestView(ActivityRegistrationRequestService service) {
        this.service = service;
        String missing = getTranslation("activity-registration-request.missing");

        activityName.setLabel(getTranslation("activity-registration-request.activity-name"));
        plannedStartDate.setLabel(getTranslation("activity-registration-request.planned-start-date"));
        plannedEndDate.setLabel(getTranslation("activity-registration-request.planned-end-date"));
        location.setLabel(getTranslation("activity-registration-request.location"));
        proposedSupervisorName.setLabel(getTranslation("activity-registration-request.proposed-supervisor"));
        contactEmail.setLabel(getTranslation("activity-registration-request.contact-email"));
        contactEmail.setI18n(new EmailField.EmailFieldI18n()
                .setRequiredErrorMessage(missing)
                .setPatternErrorMessage(getTranslation("activity-registration-request.email-invalid")));

        // UC-001 A2: Every detail is required and has a maximum length.
        binder.forField(activityName).asRequired(missing)
                .withValidator(new StringLengthValidator(
                        getTranslation("activity-registration-request.activity-name-too-long"), 1, 100))
                .bind("activityName");
        // UC-001 BR-002: The planned start date is today or later.
        binder.forField(plannedStartDate).asRequired(missing)
                .withValidator(date -> !date.isBefore(service.today()),
                        getTranslation("activity-registration-request.start-in-past"))
                .bind("plannedStartDate");
        // UC-001 BR-002: The planned end date is on or after the planned start date.
        binder.forField(plannedEndDate).asRequired(missing)
                .withValidator(date -> plannedStartDate.getValue() == null
                        || !date.isBefore(plannedStartDate.getValue()),
                        getTranslation("activity-registration-request.end-before-start"))
                .bind("plannedEndDate");
        plannedStartDate.addValueChangeListener(event -> {
            if (plannedEndDate.getValue() != null) {
                binder.validate();
            }
        });
        binder.forField(location).asRequired(missing)
                .withValidator(new StringLengthValidator(
                        getTranslation("activity-registration-request.location-too-long"), 1, 200))
                .bind("location");
        binder.forField(proposedSupervisorName).asRequired(missing)
                .withValidator(new StringLengthValidator(
                        getTranslation("activity-registration-request.proposed-supervisor-too-long"), 1, 100))
                .bind("proposedSupervisorName");
        // UC-001 A2: The contact email address is valid and at most 254 characters.
        binder.forField(contactEmail).asRequired(missing)
                .withValidator(new EmailValidator(getTranslation("activity-registration-request.email-invalid")))
                .withValidator(new StringLengthValidator(
                        getTranslation("activity-registration-request.email-too-long"), 1, 254))
                .bind("contactEmail");

        Button submit = new Button(getTranslation("activity-registration-request.submit"), event -> submit());
        submit.addThemeVariants(ButtonVariant.PRIMARY);
        result.setId("activity-registration-request-result");

        // UC-001 BR-001: The form asks for no data about Participants.
        FormLayout form = new FormLayout(activityName, location, plannedStartDate, plannedEndDate,
                proposedSupervisorName, contactEmail);
        setPadding(false);
        setSpacing(false);
        addClassNames("bok-auth", "bok-public");
        Paragraph intro = new Paragraph(getTranslation("activity-registration-request.intro"));
        intro.addClassName("bok-lead");
        add(Bok.brand(), Bok.card(new H1(getTranslation("activity-registration-request.title")), intro, form,
                result, Bok.actions(submit)));
    }

    private void submit() {
        SubmitActivityRegistrationRequest request;
        try {
            request = binder.writeRecord();
        }
        catch (ValidationException ex) {
            // UC-001 A2: every refused detail is marked at once, nothing is stored or sent
            result.setText("");
            return;
        }
        try {
            SubmitOutcome outcome = service.submitPublic(request);
            if (outcome == SubmitOutcome.CONFIRMATION_SENT) {
                result.setText(getTranslation("activity-registration-request.sent", request.contactEmail().strip()));
                binder.readRecord(new SubmitActivityRegistrationRequest("", null, null, "", "", ""));
            }
            else {
                // UC-001 A4: nothing is stored; the Requester can submit again
                result.setText(getTranslation("activity-registration-request.not-sent"));
            }
        }
        catch (InvalidPlannedDatesException ex) {
            // the day changed between the check of the form and the check of the service
            binder.validate();
            result.setText("");
        }
    }

    @Override
    public String getPageTitle() {
        return getTranslation("activity-registration-request.title");
    }
}
