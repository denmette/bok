package dev.casteels.baropkamp.activity.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.Route;
import dev.casteels.baropkamp.account.ui.MainLayout;
import dev.casteels.baropkamp.account.ui.StaffUserSession;
import dev.casteels.baropkamp.activity.ActivityEndedException;
import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.activity.ActivitySettings;
import dev.casteels.baropkamp.activity.ActivitySettingsService;
import dev.casteels.baropkamp.activity.EndOfActivityPolicy;
import dev.casteels.baropkamp.activity.InvalidTimeZoneException;
import dev.casteels.baropkamp.activity.StoredActivitySettings;
import dev.casteels.baropkamp.activity.TimeZoneLockedException;
import dev.casteels.baropkamp.ui.Bok;
import dev.casteels.baropkamp.ui.Toast;
import jakarta.annotation.security.RolesAllowed;
import java.time.ZoneId;
import java.util.List;

/**
 * UC-005 Configure Activity Settings: a Supervisor sets the general bar settings of the Selected Activity.
 */
@Menu(title = "activity-settings.title", order = 10, icon = "vaadin:cog-o")
@Route(value = "activity/settings", layout = MainLayout.class)
@RolesAllowed("SUPERVISOR")
public class ConfigureActivitySettingsView extends VerticalLayout implements HasDynamicTitle, BeforeEnterObserver {

    private static final List<String> ZONES = ZoneId.getAvailableZoneIds().stream()
            .filter(zone -> zone.contains("/") && zone.length() <= 50).sorted().toList();

    private final ActivitySettingsService service;

    private final IntegerField duration = new IntegerField();
    private final Checkbox multipleUnits = new Checkbox();
    private final RadioButtonGroup<EndOfActivityPolicy> policy = new RadioButtonGroup<>();
    private final ComboBox<String> timeZone = new ComboBox<>();
    private final Binder<ActivitySettings> binder = new Binder<>(ActivitySettings.class);
    private final Button save = new Button();
    private final Div ended = new Div();
    // the Activity whose settings are shown; another tab of the session can select another one (A6)
    private long activityId;

    public ConfigureActivitySettingsView(ActivitySettingsService service) {
        this.service = service;
        // UC-005 BR-008: the Dutch labels and messages of the screen
        duration.setLabel(getTranslation("activity-settings.duration"));
        duration.setStepButtonsVisible(true);
        multipleUnits.setLabel(getTranslation("activity-settings.multiple-units"));
        policy.setLabel(getTranslation("activity-settings.policy"));
        policy.setItems(EndOfActivityPolicy.values());
        policy.setItemLabelGenerator(value -> getTranslation(value == EndOfActivityPolicy.REFUND
                ? "activity-settings.policy.refund" : "activity-settings.policy.encourage-spending"));
        timeZone.setLabel(getTranslation("activity-settings.time-zone"));
        // the IANA time zone names to choose from; a typed name is checked as well (A3)
        timeZone.setItems(ZONES);
        timeZone.setAllowCustomValue(true);
        timeZone.addCustomValueSetListener(event -> timeZone.setValue(event.getDetail().strip()));
        Bok.namedList(timeZone);

        String invalidDuration = getTranslation("activity-settings.invalid-duration");
        String invalidTimeZone = getTranslation("activity-settings.invalid-time-zone");
        // UC-005 BR-001: a whole number of minutes above 0, no business minimum or maximum (A2)
        binder.forField(duration).asRequired(invalidDuration)
                .withValidator(minutes -> minutes > 0, invalidDuration)
                .bind("barSessionDurationMinutes");
        binder.forField(multipleUnits).bind("multipleUnitsAllowed");
        binder.forField(policy).asRequired().bind("endOfActivityPolicy");
        // UC-005 A3: an IANA time zone name of at most 50 characters
        binder.forField(timeZone).asRequired(invalidTimeZone)
                .withValidator(name -> name.length() <= 50 && ZoneId.getAvailableZoneIds().contains(name),
                        invalidTimeZone)
                .bind("timeZone");

        save.setText(getTranslation("activity-settings.save"));
        save.addThemeVariants(ButtonVariant.PRIMARY);
        save.addClickListener(event -> save());

        setPadding(false);
        setSpacing(false);
        addClassName("bok-page");
        ended.add(Bok.alert(Bok.Alert.INFO, new Span(getTranslation("activity-settings.ended"))));
        ended.setVisible(false);
        Div card = Bok.card(ended, new FormLayout(duration, timeZone, multipleUnits, policy), Bok.actions(save));
        card.getStyle().set("max-width", "720px");
        add(new H1(getTranslation("activity-settings.title")), card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        activityId = selectedActivityId();
        show(service.settings(activityId, staffUserId()));
    }

    private void show(StoredActivitySettings stored) {
        binder.readRecord(stored.settings());
        // UC-005 A4, BR-006: an ended Activity shows its settings without allowing changes
        boolean changeable = stored.changeable();
        binder.setReadOnly(!changeable);
        save.setVisible(changeable);
        ended.setVisible(!changeable);
        // UC-005 step 2, BR-005: in status Active the time zone is shown but cannot be changed
        timeZone.setReadOnly(!stored.timeZoneChangeable());
        timeZone.setHelperText(changeable && !stored.timeZoneChangeable()
                ? getTranslation("activity-settings.time-zone-locked") : null);
    }

    private void save() {
        ActivitySettings settings;
        try {
            settings = binder.writeRecord();
        }
        catch (ValidationException ex) {
            // UC-005 A2, A3: the invalid setting is marked and nothing is stored
            return;
        }
        if (selectedActivityId() != activityId) {
            // UC-005 A6: another Activity was selected meanwhile; nothing is stored
            Toast.error(getTranslation("activity-settings.other-activity"));
            return;
        }
        try {
            service.save(activityId, staffUserId(), settings);
            Toast.success(getTranslation("activity-settings.saved"));
        }
        catch (InvalidTimeZoneException ex) {
            timeZone.setErrorMessage(getTranslation("activity-settings.invalid-time-zone"));
            timeZone.setInvalid(true);
        }
        catch (TimeZoneLockedException ex) {
            // UC-005 A1: nothing is stored and the stored time zone stays
            Toast.error(getTranslation("activity-settings.time-zone-locked"));
            show(service.settings(activityId, staffUserId()));
        }
        catch (ActivityEndedException ex) {
            // UC-005 A5: the Activity ended meanwhile; nothing is stored, the settings are shown read-only
            Toast.error(getTranslation("activity-settings.ended"));
            show(service.settings(activityId, staffUserId()));
        }
    }

    private static long selectedActivityId() {
        return StaffUserSession.selectedActivity().map(ActivityOfStaffUser::id).orElseThrow();
    }

    private static long staffUserId() {
        return StaffUserSession.staffUser().orElseThrow().userAccountId();
    }

    @Override
    public String getPageTitle() {
        return getTranslation("activity-settings.title");
    }
}
