package dev.casteels.baropkamp.activity.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.validator.StringLengthValidator;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.Route;
import dev.casteels.baropkamp.account.ui.MainLayout;
import dev.casteels.baropkamp.activity.ActivityService;
import dev.casteels.baropkamp.activity.CreateActivity;
import dev.casteels.baropkamp.activity.CreatedActivity;
import dev.casteels.baropkamp.activity.InvalidActivityDatesException;
import dev.casteels.baropkamp.ui.Bok;
import jakarta.annotation.security.RolesAllowed;
import java.util.UUID;

/**
 * UC-003 Create Activity: the Platform Host creates an Activity directly, without an Activity Registration
 * Request. Texts of UC-003 steps 2, 3 and 5; labels and field messages of UC-001 (UC-003 A1).
 */
@Menu(title = "platform.create-activity", order = 2, icon = "vaadin:plus-circle-o")
@Route(value = "activities/new", layout = MainLayout.class)
@RolesAllowed("PLATFORM_HOST")
public class CreateActivityView extends VerticalLayout implements HasDynamicTitle {

    private final ActivityService activityService;

    private final TextField name = new TextField();
    private final DatePicker plannedStartDate = new DatePicker();
    private final DatePicker plannedEndDate = new DatePicker();
    private final TextField location = new TextField();
    private final Binder<CreateActivity> binder = new Binder<>(CreateActivity.class);
    private final Button appoint = new Button();
    private UUID createdActivityId;

    public CreateActivityView(ActivityService activityService) {
        this.activityService = activityService;
        String missing = getTranslation("activity-registration-request.missing");

        name.setLabel(getTranslation("activity-registration-request.activity-name"));
        plannedStartDate.setLabel(getTranslation("activity-registration-request.planned-start-date"));
        plannedEndDate.setLabel(getTranslation("activity-registration-request.planned-end-date"));
        location.setLabel(getTranslation("activity-registration-request.location"));

        // UC-003 A1: Every detail is required and has a maximum length.
        binder.forField(name).asRequired(missing)
                .withValidator(new StringLengthValidator(
                        getTranslation("activity-registration-request.activity-name-too-long"), 1, 100))
                .bind("name");
        // UC-003 BR-001: The planned start date is today or later (UC-001 BR-002).
        binder.forField(plannedStartDate).asRequired(missing)
                .withValidator(date -> !date.isBefore(activityService.today()),
                        getTranslation("activity-registration-request.start-in-past"))
                .bind("plannedStartDate");
        // UC-003 BR-001: The planned end date is on or after the planned start date (UC-001 BR-002).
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

        Button create = new Button(getTranslation("create-activity.create"), event -> create());
        create.setId("create-activity");
        create.addThemeVariants(ButtonVariant.PRIMARY);

        setPadding(false);
        setSpacing(false);
        addClassName("bok-page");
        Div card = Bok.card(new FormLayout(name, location, plannedStartDate, plannedEndDate), Bok.actions(create));
        card.getStyle().set("max-width", "720px");
        appoint.setText(getTranslation("platform.appoint-primary"));
        appoint.addClickListener(event -> UI.getCurrent().navigate(AppointPrimarySupervisorView.class,
                createdActivityId.toString()));
        appoint.setId("appoint-new-activity");
        appoint.setVisible(false);
        add(new H1(getTranslation("create-activity.title")), card, appoint);
    }

    private void create() {
        CreateActivity details;
        try {
            details = binder.writeRecord();
        }
        catch (ValidationException ex) {
            // UC-003 A1: every missing or invalid detail is marked with its reason
            return;
        }
        try {
            CreatedActivity created = activityService.create(details);
            binder.readRecord(new CreateActivity("", null, null, ""));
            Notification.show(getTranslation("create-activity.created", created.name()))
                    .addThemeVariants(NotificationVariant.SUCCESS);
            // UC-003 step 5: the offer to appoint the Primary Supervisor of the new Activity (UC-004)
            createdActivityId = created.publicId();
            appoint.setVisible(true);
        }
        catch (InvalidActivityDatesException ex) {
            // the day changed between the check of the form and the check of the service
            binder.validate();
        }
    }

    @Override
    public String getPageTitle() {
        return getTranslation("create-activity.title");
    }
}
