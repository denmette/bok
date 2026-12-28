package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.spring.security.AuthenticationContext;
import dev.casteels.baropkamp.account.SelectedActivityService;
import dev.casteels.baropkamp.account.SignedInStaffUser;
import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.security.StaffUserSession;
import jakarta.annotation.security.PermitAll;
import java.util.List;
import java.util.Optional;

/**
 * The frame of every screen after sign-in: the activity selector (UC-016) and "Afmelden" (UC-045).
 */
@PermitAll
public class MainLayout extends AppLayout implements AfterNavigationObserver {

    private final SelectedActivityService selectedActivityService;
    private final AuthenticationContext authenticationContext;
    private final Browser browser;

    private final Select<ActivityOfStaffUser> activitySelector = new Select<>();
    private boolean updating;

    public MainLayout(SelectedActivityService selectedActivityService, AuthenticationContext authenticationContext,
            Browser browser) {
        this.selectedActivityService = selectedActivityService;
        this.authenticationContext = authenticationContext;
        this.browser = browser;

        Span title = new Span("Bar op Kamp");
        title.addClassName("app-title");
        activitySelector.setLabel(getTranslation("activity-selector.label"));
        activitySelector.setId("activity-selector");
        // UC-016 step 2: every Activity with the role of the Staff User in it
        activitySelector.setItemLabelGenerator(activity -> activity.name() + " ("
                + getTranslation("activity-role." + activity.role().name()) + ")");
        activitySelector.addValueChangeListener(event -> {
            if (!updating && event.isFromClient() && event.getValue() != null) {
                select(event.getValue());
            }
        });
        Button signOut = new Button(getTranslation("sign-out.button"), click -> signOut());
        signOut.setId("sign-out");

        HorizontalLayout bar = new HorizontalLayout(title, activitySelector, signOut);
        bar.setWidthFull();
        bar.setAlignItems(FlexComponent.Alignment.BASELINE);
        bar.expand(activitySelector);
        bar.getStyle().set("padding", "0 var(--vaadin-padding-m, 1rem)");
        addToNavbar(bar);
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        Optional<SignedInStaffUser> staffUser = StaffUserSession.staffUser();
        List<ActivityOfStaffUser> activities = staffUser
                .map(user -> selectedActivityService.activities(user.userAccountId()))
                .orElse(List.of());
        updating = true;
        activitySelector.setItems(activities);
        Optional<Long> selected = StaffUserSession.selectedActivity().map(ActivityOfStaffUser::id);
        activitySelector.setValue(activities.stream()
                .filter(activity -> selected.filter(id -> id == activity.id()).isPresent())
                .findFirst().orElse(null));
        updating = false;
        // UC-016 precondition: a role in at least one Activity
        activitySelector.setVisible(!activities.isEmpty());
    }

    // UC-016 step 4: the Selected Activity, remembered as selected last, and its dashboard
    private void select(ActivityOfStaffUser activity) {
        long staffUser = StaffUserSession.staffUser().orElseThrow().userAccountId();
        StaffUserSession.select(selectedActivityService.select(staffUser, activity.id()));
        UI ui = UI.getCurrent();
        if (getContent() instanceof DashboardView) {
            ui.refreshCurrentRoute(false);
        }
        else {
            ui.navigate(DashboardView.class);
        }
    }

    // UC-045 step 2: ends the session in this browser; the Activity selected last stays remembered
    private void signOut() {
        browser.forgetSignedIn();
        authenticationContext.logout();
    }
}
