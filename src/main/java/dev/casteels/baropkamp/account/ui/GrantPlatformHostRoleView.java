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
import dev.casteels.baropkamp.account.AlreadyPlatformHostException;
import dev.casteels.baropkamp.account.GrantedPlatformHostRole;
import dev.casteels.baropkamp.account.NotEligibleForPlatformHostException;
import dev.casteels.baropkamp.account.PlatformHostCandidate;
import dev.casteels.baropkamp.account.PlatformHostRoleService;
import dev.casteels.baropkamp.account.UserAccountSummary;
import dev.casteels.baropkamp.ui.Bok;
import jakarta.annotation.security.RolesAllowed;

/**
 * UC-049 Grant Platform Host Role: the Platform Host finds a User Account by name or email address, chooses to
 * grant it the role and confirms.
 */
@Menu(title = "platform.grant-platform-host", order = 6, icon = "vaadin:key")
@Route(value = "platform-hosts/new", layout = MainLayout.class)
@RolesAllowed("PLATFORM_HOST")
public class GrantPlatformHostRoleView extends VerticalLayout implements HasDynamicTitle {

    private final PlatformHostRoleService service;
    private final SignedInPlatformHost signedInPlatformHost;

    private final TextField search = new TextField();
    private final Grid<UserAccountSummary> results = new Grid<>();
    private final Button grant = new Button();
    private final Paragraph result = new Paragraph();

    public GrantPlatformHostRoleView(PlatformHostRoleService service, SignedInPlatformHost signedInPlatformHost) {
        this.service = service;
        this.signedInPlatformHost = signedInPlatformHost;

        search.setLabel(getTranslation("grant-platform-host.search"));
        search.setId("platform-host-search");
        search.setClearButtonVisible(true);
        // UC-045 BR-001: typing in a search that shows its results while typing is an action (OQ-192)
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.setValueChangeTimeout(300);
        search.addValueChangeListener(event -> refreshResults());
        results.setId("platform-host-results");
        results.addColumn(UserAccountSummary::name).setHeader(getTranslation("appoint-primary.column-name"))
                .setPartNameGenerator(account -> "bok-strong");
        results.addColumn(UserAccountSummary::email).setHeader(getTranslation("appoint-primary.column-email"));
        results.addColumn(account -> getTranslation("user-account.status." + account.status().value()))
                .setHeader(getTranslation("appoint-primary.column-status"));
        results.setHeight("260px");
        results.setVisible(false);
        results.asSingleSelect().addValueChangeListener(event -> grant.setEnabled(event.getValue() != null));

        // UC-049 step 1: the Platform Host chooses to grant the selected User Account the role
        grant.setText(getTranslation("grant-platform-host.grant"));
        grant.setId("grant-platform-host");
        grant.addThemeVariants(ButtonVariant.PRIMARY);
        grant.setEnabled(false);
        grant.addClickListener(event -> check(results.asSingleSelect().getValue()));
        result.setId("grant-platform-host-result");

        setPadding(false);
        setSpacing(false);
        addClassName("bok-page");
        Div card = Bok.card(search, results, Bok.actions(grant), result);
        card.getStyle().set("max-width", "720px");
        add(new H1(getTranslation("grant-platform-host.title")), card);
    }

    private void refreshResults() {
        String term = search.getValue().strip();
        results.setVisible(!term.isEmpty());
        if (!term.isEmpty()) {
            results.setItems(query -> service.search(term, query.getOffset(), query.getLimit()).stream(),
                    query -> service.count(term));
        }
    }

    // UC-049 step 2: checks the User Account and asks for confirmation
    private void check(UserAccountSummary account) {
        result.setText("");
        PlatformHostCandidate candidate;
        try {
            candidate = service.check(account.id());
        }
        catch (NotEligibleForPlatformHostException | AlreadyPlatformHostException ex) {
            refused(ex);
            return;
        }
        String text = getTranslation("grant-platform-host.confirmation", candidate.name(), candidate.email());
        if (candidate.invited()) {
            // UC-049 A1: the role takes effect only when the Invitation is completed (BR-001)
            text += " " + getTranslation("grant-platform-host.confirmation-invited", candidate.name());
        }
        ConfirmDialog confirmation = new ConfirmDialog(getTranslation("grant-platform-host.title"), text,
                getTranslation("grant-platform-host.confirm"), event -> grant(candidate));
        // UC-049 A4: not confirming changes nothing
        confirmation.setCancelable(true);
        confirmation.setCancelText(getTranslation("grant-platform-host.cancel"));
        confirmation.setId("grant-platform-host-confirmation");
        confirmation.open();
    }

    // UC-049 steps 3 to 5
    private void grant(PlatformHostCandidate candidate) {
        GrantedPlatformHostRole granted;
        try {
            granted = service.grant(candidate.id(), signedInPlatformHost.id());
        }
        catch (NotEligibleForPlatformHostException | AlreadyPlatformHostException ex) {
            refused(ex);
            return;
        }
        // UC-049 A5: the role stays granted; the message says the email was not sent
        if (granted.emailSent()) {
            // UC-049: a success is a toast, as on the other screens
            Notification.show(getTranslation("grant-platform-host.granted", granted.name()))
                    .addThemeVariants(NotificationVariant.SUCCESS);
        }
        else {
            result.setText(getTranslation("grant-platform-host.not-sent", granted.name()));
        }
    }

    private void refused(RuntimeException ex) {
        result.setText(ex instanceof AlreadyPlatformHostException already
                // UC-049 A3
                ? getTranslation("grant-platform-host.already", already.name())
                // UC-049 A2
                : getTranslation("grant-platform-host.not-eligible"));
    }

    @Override
    public String getPageTitle() {
        return getTranslation("grant-platform-host.title");
    }
}
