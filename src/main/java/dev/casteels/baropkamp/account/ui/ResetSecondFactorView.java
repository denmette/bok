package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.Route;
import dev.casteels.baropkamp.account.NoSecondFactorException;
import dev.casteels.baropkamp.account.OwnSecondFactorException;
import dev.casteels.baropkamp.account.SecondFactorResetCandidate;
import dev.casteels.baropkamp.account.SecondFactorResetOutcome;
import dev.casteels.baropkamp.account.SecondFactorResetService;
import dev.casteels.baropkamp.account.UserAccountSummary;
import dev.casteels.baropkamp.ui.Bok;
import jakarta.annotation.security.RolesAllowed;

/**
 * UC-051 Reset Second Factor: the Platform Host finds a User Account by name or email address, chooses
 * "Tweestapsverificatie resetten" and confirms having checked the identity of the person.
 */
@Menu(title = "platform.reset-second-factor", order = 7, icon = "vaadin:unlock")
@Route(value = "second-factor-reset", layout = MainLayout.class)
@RolesAllowed("PLATFORM_HOST")
public class ResetSecondFactorView extends VerticalLayout implements HasDynamicTitle {

    private final SecondFactorResetService service;
    private final SignedInPlatformHost signedInPlatformHost;

    private final TextField search = new TextField();
    private final Grid<UserAccountSummary> results = new Grid<>();
    private final Button reset = new Button();
    private final Paragraph result = new Paragraph();

    public ResetSecondFactorView(SecondFactorResetService service, SignedInPlatformHost signedInPlatformHost) {
        this.service = service;
        this.signedInPlatformHost = signedInPlatformHost;

        search.setLabel(getTranslation("reset-second-factor.search"));
        search.setId("reset-second-factor-search");
        search.setClearButtonVisible(true);
        // UC-045 BR-001: typing in a search that shows its results while typing is an action (OQ-192)
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.setValueChangeTimeout(300);
        search.addValueChangeListener(event -> refreshResults());
        results.setId("reset-second-factor-results");
        results.addColumn(UserAccountSummary::name).setHeader(getTranslation("appoint-primary.column-name"))
                .setPartNameGenerator(account -> "bok-strong");
        results.addColumn(UserAccountSummary::email).setHeader(getTranslation("appoint-primary.column-email"));
        results.addColumn(account -> getTranslation("user-account.status." + account.status().value()))
                .setHeader(getTranslation("appoint-primary.column-status"));
        results.setHeight("260px");
        results.setVisible(false);
        results.asSingleSelect().addValueChangeListener(event -> reset.setEnabled(event.getValue() != null));

        // UC-051 step 1: the Platform Host chooses to reset the Second Factor of the selected User Account
        reset.setText(getTranslation("reset-second-factor.reset"));
        reset.setId("reset-second-factor");
        reset.addThemeVariants(ButtonVariant.PRIMARY);
        reset.setEnabled(false);
        reset.addClickListener(event -> check(results.asSingleSelect().getValue()));
        result.setId("reset-second-factor-result");

        setPadding(false);
        setSpacing(false);
        addClassName("bok-page");
        Div card = Bok.card(search, results, Bok.actions(reset), result);
        card.getStyle().set("max-width", "720px");
        add(new H1(getTranslation("reset-second-factor.title")), card);
    }

    private void refreshResults() {
        String term = search.getValue().strip();
        results.setVisible(!term.isEmpty());
        if (!term.isEmpty()) {
            results.setItems(query -> service.search(term, query.getOffset(), query.getLimit()).stream(),
                    query -> service.count(term));
        }
    }

    // UC-051 step 2: checks the User Account and asks for the confirmation of BR-002
    private void check(UserAccountSummary account) {
        result.setText("");
        SecondFactorResetCandidate candidate;
        try {
            candidate = service.check(account.id(), signedInPlatformHost.id());
        }
        catch (OwnSecondFactorException | NoSecondFactorException ex) {
            refused(ex);
            return;
        }
        String text = getTranslation("reset-second-factor.confirmation", candidate.name(), candidate.email());
        if (candidate.platformHost()) {
            // UC-051 A3: a Platform Host sets up a new Second Factor at the next password sign-in (BR-003)
            text += " " + getTranslation("reset-second-factor.confirmation-platform-host", candidate.name());
        }
        // UC-051 BR-002: the reset happens only after the Platform Host confirms having checked the identity
        ConfirmDialog confirmation = new ConfirmDialog(getTranslation("reset-second-factor.title"), text,
                getTranslation("reset-second-factor.confirm"), event -> reset(candidate));
        // UC-051 A4: not confirming changes nothing
        confirmation.setCancelable(true);
        confirmation.setCancelText(getTranslation("reset-second-factor.cancel"));
        confirmation.setId("reset-second-factor-confirmation");
        confirmation.open();
    }

    // UC-051 steps 3 to 5
    private void reset(SecondFactorResetCandidate candidate) {
        SecondFactorResetOutcome outcome;
        try {
            outcome = service.reset(candidate.id(), signedInPlatformHost.id());
        }
        catch (OwnSecondFactorException | NoSecondFactorException ex) {
            refused(ex);
            return;
        }
        // UC-051 A5: the Second Factor stays reset; the message says the email was not sent
        if (outcome.emailSent()) {
            // UC-051 step 5: a success is a toast, as on the other screens
            Notification.show(getTranslation("reset-second-factor.done", outcome.name()))
                    .addThemeVariants(NotificationVariant.SUCCESS);
        }
        else {
            result.setText(getTranslation("reset-second-factor.not-sent", outcome.name()));
        }
    }

    private void refused(RuntimeException ex) {
        result.setText(ex instanceof NoSecondFactorException none
                // UC-051 A2
                ? getTranslation("reset-second-factor.none", none.name())
                // UC-051 A1, BR-001
                : getTranslation("reset-second-factor.own"));
    }

    @Override
    public String getPageTitle() {
        return getTranslation("reset-second-factor.title");
    }
}
