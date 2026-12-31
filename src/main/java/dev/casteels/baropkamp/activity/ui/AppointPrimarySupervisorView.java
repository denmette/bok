package dev.casteels.baropkamp.activity.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.Route;
import dev.casteels.baropkamp.account.AppointPrimarySupervisor;
import dev.casteels.baropkamp.account.PrimarySupervisorAppointment;
import dev.casteels.baropkamp.account.PrimarySupervisorService;
import dev.casteels.baropkamp.account.ReplacementChoiceRequiredException;
import dev.casteels.baropkamp.account.UserAccountSummary;
import dev.casteels.baropkamp.account.ui.MainLayout;
import dev.casteels.baropkamp.account.ui.SignedInPlatformHost;
import dev.casteels.baropkamp.activity.ActivityOption;
import dev.casteels.baropkamp.ui.Bok;
import dev.casteels.baropkamp.ui.Toast;
import jakarta.annotation.security.RolesAllowed;
import java.util.Optional;
import java.util.UUID;

/**
 * UC-004 Appoint Primary Supervisor: the Platform Host chooses an Activity and appoints its Primary Supervisor,
 * from a search of all User Accounts or by name and email address, and confirms; one step at a time. Texts of
 * UC-004 steps 1-3 and 7, A1-A5 and A9-A11; field messages of UC-009 A2 and A4 (UC-004 A5).
 */
@Menu(title = "platform.appoint-primary", order = 3, icon = "vaadin:user-star")
@Route(value = "activities/primary-supervisor", layout = MainLayout.class)
@RolesAllowed("PLATFORM_HOST")
public class AppointPrimarySupervisorView extends VerticalLayout
        implements HasDynamicTitle, HasUrlParameter<String> {

    private static final int MAX_NAME = 100;
    private static final int MAX_EMAIL = 254;

    private final PrimarySupervisorService service;
    private final SignedInPlatformHost signedInPlatformHost;

    private final ComboBox<ActivityOption> activity = new ComboBox<>();
    private final Paragraph current = new Paragraph();
    private final RadioButtonGroup<Boolean> formerAccess = new RadioButtonGroup<>();
    private final TextField search = new TextField();
    private final Grid<UserAccountSummary> results = new Grid<>();
    private final TextField name = new TextField();
    private final EmailField email = new EmailField();
    private final Button appoint = new Button();
    private final Paragraph summaryActivity = new Paragraph();
    private final Paragraph summaryPerson = new Paragraph();
    private final Paragraph summaryFormer = new Paragraph();
    private final Span[] stepLabels = new Span[3];
    private final Div[] steps = new Div[3];

    public AppointPrimarySupervisorView(PrimarySupervisorService service, SignedInPlatformHost signedInPlatformHost) {
        this.service = service;
        this.signedInPlatformHost = signedInPlatformHost;

        // UC-004 step 1, precondition: Activities in status Preparation, Active, Completed or Interrupted
        activity.setLabel(getTranslation("appoint-primary.activity"));
        activity.setId("appoint-activity");
        activity.setItems(service.activities());
        activity.setItemLabelGenerator(ActivityOption::name);
        activity.addValueChangeListener(event -> showCurrent());
        // NFR-008: Vaadin 25.4.1 leaves the ComboBox list (role listbox) without a name;
        // shortcut: name it ourselves, remove once Vaadin names its scroller
        activity.addAttachListener(event -> activity.getElement().executeJs("""
                const name = () => this.querySelector(':scope > [slot=overlay]')?.setAttribute('aria-label', $0);
                name();
                new MutationObserver(name).observe(this, {childList: true});""", activity.getLabel()));

        current.setId("current-primary");
        current.setVisible(false);
        formerAccess.setId("former-access");
        formerAccess.setItems(true, false);
        formerAccess.setItemLabelGenerator(member -> getTranslation(
                member ? "appoint-primary.former-member" : "appoint-primary.former-none"));
        formerAccess.setVisible(false);

        // UC-004 BR-007: every User Account of the platform is found by name or email address
        search.setLabel(getTranslation("appoint-primary.search"));
        search.setId("account-search");
        search.setClearButtonVisible(true);
        // UC-045 BR-001: typing in a search that shows its results while typing is an action (OQ-192)
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.setValueChangeTimeout(300);
        search.addValueChangeListener(event -> refreshResults());
        results.setId("account-results");
        results.addColumn(UserAccountSummary::name).setHeader(getTranslation("appoint-primary.column-name"))
                .setPartNameGenerator(account -> "bok-strong");
        results.addColumn(UserAccountSummary::email).setHeader(getTranslation("appoint-primary.column-email"));
        results.addColumn(account -> getTranslation("appoint-primary.status." + account.status().value()))
                .setHeader(getTranslation("appoint-primary.column-status"));
        // the grid fetches only the rows it shows, however many User Accounts match
        results.setHeight("260px");
        results.setVisible(false);
        results.asSingleSelect().addValueChangeListener(event -> {
            // UC-004 step 3: choosing a User Account fills in its name and email address
            if (event.getValue() != null) {
                name.setValue(event.getValue().name());
                email.setValue(event.getValue().email());
            }
        });

        name.setLabel(getTranslation("create-user-account.name"));
        name.setId("appoint-name");
        email.setLabel(getTranslation("create-user-account.email"));
        email.setId("appoint-email");
        email.setMaxLength(MAX_EMAIL);

        appoint.setText(getTranslation("appoint-primary.appoint"));
        appoint.addClickListener(event -> appoint());
        appoint.setId("appoint");
        appoint.addThemeVariants(ButtonVariant.PRIMARY);

        summaryActivity.setId("summary-activity");
        summaryPerson.setId("summary-person");
        summaryFormer.setId("summary-former");

        Paragraph lead = new Paragraph(getTranslation("appoint-primary.lead"));
        lead.addClassName("bok-lead");
        Paragraph orEnter = new Paragraph(getTranslation("appoint-primary.or-enter"));
        orEnter.addClassName("bok-muted");
        // UC-004 step 1 and A4, step 2, step 3: one step at a time
        steps[0] = new Div(activity, current, formerAccess, Bok.actions(next(this::leaveActivityStep)));
        steps[1] = new Div(search, results, orEnter, new FormLayout(name, email),
                Bok.actions(back(0), next(this::leavePersonStep)));
        steps[2] = new Div(summaryActivity, summaryPerson, summaryFormer, Bok.actions(back(1), appoint));
        Div stepper = new Div();
        stepper.addClassName("bok-stepper");
        for (int step = 0; step < 3; step++) {
            stepLabels[step] = new Span(new Span(String.valueOf(step + 1)),
                    new Span(getTranslation("appoint-primary.step-" + (step + 1))));
            stepper.add(stepLabels[step]);
        }
        setPadding(false);
        setSpacing(false);
        addClassName("bok-page");
        Div card = Bok.card(stepper, steps[0], steps[1], steps[2]);
        card.getStyle().set("max-width", "720px");
        add(new H1(getTranslation("appoint-primary.title")), lead, card);
        show(0);
    }

    private Button next(Runnable action) {
        Button next = new Button(getTranslation("appoint-primary.next"), event -> action.run());
        next.addThemeVariants(ButtonVariant.PRIMARY);
        return next;
    }

    private Button back(int step) {
        return new Button(getTranslation("appoint-primary.back"), event -> show(step));
    }

    private void show(int step) {
        for (int index = 0; index < 3; index++) {
            steps[index].setVisible(index == step);
            stepLabels[index].getElement().setAttribute("data-state",
                    index < step ? "done" : index == step ? "current" : "next");
        }
        if (step == 1) {
            search.focus();
        }
    }

    private void leaveActivityStep() {
        if (activity.getValue() == null) {
            activity.setErrorMessage(getTranslation("activity-registration-request.missing"));
            activity.setInvalid(true);
            return;
        }
        activity.setInvalid(false);
        // UC-004 BR-003: the remaining access of a replaced Primary Supervisor is never chosen by default
        if (formerAccess.isVisible() && formerAccess.getValue() == null) {
            formerAccess.setErrorMessage(getTranslation("appoint-primary.former-access-missing"));
            formerAccess.setInvalid(true);
            return;
        }
        formerAccess.setInvalid(false);
        show(1);
    }

    private void leavePersonStep() {
        if (!validPerson()) {
            return;
        }
        summaryActivity.setText(getTranslation("appoint-primary.summary-activity", activity.getValue().name()));
        summaryPerson.setText(getTranslation("appoint-primary.summary-person", name.getValue().strip(),
                email.getValue().strip()));
        summaryFormer.setVisible(formerAccess.isVisible());
        if (formerAccess.isVisible()) {
            summaryFormer.setText(formerAccess.getLabel() + " "
                    + formerAccess.getItemLabelGenerator().apply(formerAccess.getValue()));
        }
        appoint.setEnabled(true);
        show(2);
    }

    // UC-004 A4: the current Primary Supervisor is shown, with the choice of the remaining access
    private void showCurrent() {
        formerAccess.clear();
        formerAccess.setInvalid(false);
        Optional<UserAccountSummary> primary = Optional.ofNullable(activity.getValue())
                .flatMap(option -> service.currentPrimarySupervisor(option.id()));
        primary.ifPresent(person -> {
            current.setText(getTranslation("appoint-primary.current", person.name(), person.email()));
            formerAccess.setLabel(getTranslation("appoint-primary.former-access", person.name()));
        });
        current.setVisible(primary.isPresent());
        formerAccess.setVisible(primary.isPresent());
    }

    private void refreshResults() {
        String term = search.getValue().strip();
        results.setVisible(!term.isEmpty());
        if (!term.isEmpty()) {
            results.setItems(query -> service.search(term, query.getOffset(), query.getLimit()).stream(),
                    query -> service.count(term));
        }
    }

    private void appoint() {
        Boolean keepsMember = formerAccess.isVisible() ? formerAccess.getValue() : null;
        PrimarySupervisorAppointment appointment;
        try {
            appointment = service.appoint(new AppointPrimarySupervisor(activity.getValue().id(), name.getValue(),
                    email.getValue(), keepsMember), signedInPlatformHost.id());
        }
        catch (ReplacementChoiceRequiredException ex) {
            // UC-004 BR-003: never by default; the Activity got a Primary Supervisor in the meantime
            showCurrent();
            formerAccess.setErrorMessage(getTranslation("appoint-primary.former-access-missing"));
            formerAccess.setInvalid(true);
            show(0);
            return;
        }
        String text = getTranslation(switch (appointment.outcome()) {
            case APPOINTED -> "appoint-primary.appointed";
            case INVITED -> "appoint-primary.invited";
            case DISABLED -> "appoint-primary.disabled";
            case ALREADY_PRIMARY -> "appoint-primary.already";
        }, appointment.name(), appointment.activityName());
        boolean emailExpected = appointment.outcome() == PrimarySupervisorAppointment.Outcome.APPOINTED
                || appointment.outcome() == PrimarySupervisorAppointment.Outcome.INVITED;
        if (emailExpected && !appointment.emailSent()) {
            // UC-004 A9: The appointment is kept; the message says the email was not sent.
            text += " " + getTranslation("appoint-primary.not-sent");
        }
        if (emailExpected && appointment.emailSent()) {
            Toast.success(text);
        }
        else {
            // UC-004 A3, A9, A10: kept or nothing to do, but not as asked; it stays until the Platform Host closes it
            Toast.warning(text);
        }
        appoint.setEnabled(false);
        showCurrent();
    }

    private boolean validPerson() {
        boolean valid = true;
        String nameValue = name.getValue().strip();
        // UC-004 A5: A missing or too long name is marked with the message of UC-009 A4.
        if (nameValue.isEmpty() || nameValue.length() > MAX_NAME) {
            name.setErrorMessage(getTranslation(nameValue.isEmpty() ? "create-user-account.name-missing"
                    : "create-user-account.name-too-long"));
            name.setInvalid(true);
            valid = false;
        }
        else {
            name.setInvalid(false);
        }
        String emailValue = email.getValue().strip();
        // UC-004 A5: An invalid email address is refused and marked.
        String emailError = emailValue.isEmpty() ? "create-user-account.email-missing"
                : emailValue.length() > MAX_EMAIL ? "create-user-account.email-too-long"
                : !emailValue.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$") ? "create-user-account.email-invalid" : null;
        if (emailError != null) {
            email.setErrorMessage(getTranslation(emailError));
            email.setInvalid(true);
            valid = false;
        }
        else {
            email.setInvalid(false);
        }
        return valid;
    }

    /**
     * UC-002 step 8, UC-003 step 5: opened for a new Activity, the Activity is already chosen. The address names it
     * by its public id (ADR-005); an unknown or malformed one chooses nothing, like an Activity not in the list.
     */
    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter String activityPublicId) {
        if (activityPublicId == null) {
            return;
        }
        UUID publicId;
        try {
            publicId = UUID.fromString(activityPublicId);
        }
        catch (IllegalArgumentException ex) {
            return;
        }
        activity.getListDataView().getItems().filter(option -> option.publicId().equals(publicId)).findFirst()
            .ifPresent(activity::setValue);
    }

    @Override
    public String getPageTitle() {
        return getTranslation("appoint-primary.title");
    }
}
