package dev.casteels.baropkamp.booking.ui;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.data.validator.StringLengthValidator;
import dev.casteels.baropkamp.booking.SubmitActivityRegistrationRequest;
import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * UC-001 steps 2–4: the details of an Activity Registration Request and their checks, on the public website
 * and in the application alike.
 */
class ActivityRegistrationRequestForm extends Composite<FormLayout> {

    private final TextField activityName = new TextField();
    private final DatePicker plannedStartDate = new DatePicker();
    private final DatePicker plannedEndDate = new DatePicker();
    private final TextField location = new TextField();
    private final TextField proposedSupervisorName = new TextField();
    private final EmailField contactEmail = new EmailField();
    private final Binder<SubmitActivityRegistrationRequest> binder =
            new Binder<>(SubmitActivityRegistrationRequest.class);

    ActivityRegistrationRequestForm(Supplier<LocalDate> today) {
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
                .withValidator(date -> !date.isBefore(today.get()),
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

        // UC-001 BR-001: The form asks for no data about Participants.
        getContent().add(activityName, location, plannedStartDate, plannedEndDate, proposedSupervisorName,
                contactEmail);
    }

    /** UC-001 A1 step 1: the details the application prefills; the Staff User may change them. */
    void prefill(String proposedSupervisor, String email) {
        proposedSupervisorName.setValue(proposedSupervisor);
        contactEmail.setValue(email);
    }

    /** The entered details, or empty when a detail is refused; every refused detail is marked at once (A2). */
    Optional<SubmitActivityRegistrationRequest> details() {
        try {
            return Optional.of(binder.writeRecord());
        }
        catch (ValidationException ex) {
            return Optional.empty();
        }
    }

    /** Checks the details again, when the day changed between the check of the form and that of the service. */
    void validate() {
        binder.validate();
    }

    void clear() {
        binder.readRecord(new SubmitActivityRegistrationRequest("", null, null, "", "", ""));
    }
}
