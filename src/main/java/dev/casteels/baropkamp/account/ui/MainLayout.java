package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import dev.casteels.baropkamp.account.SelectedActivityService;
import dev.casteels.baropkamp.account.SignedInStaffUser;
import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.activity.ui.AppointPrimarySupervisorView;
import dev.casteels.baropkamp.activity.ui.CreateActivityView;
import dev.casteels.baropkamp.booking.ui.DecideActivityRegistrationRequestsView;
import dev.casteels.baropkamp.security.StaffUserSession;
import dev.casteels.baropkamp.site.ui.PrivacyView;
import dev.casteels.baropkamp.ui.Bok;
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
    private final Div navigation = new Div();
    private final Span user = new Span();
    private boolean updating;

    public MainLayout(SelectedActivityService selectedActivityService, AuthenticationContext authenticationContext,
            Browser browser) {
        this.selectedActivityService = selectedActivityService;
        this.authenticationContext = authenticationContext;
        this.browser = browser;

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
        Button signOut = new Button(getTranslation("sign-out.button"), VaadinIcon.SIGN_OUT.create(),
                click -> signOut());
        signOut.setId("sign-out");

        // design system Navigation: a navy side navigation with the Selected Activity switch at the top
        navigation.addClassName("bok-nav-items");
        user.addClassName("bok-nav-user");
        Div footer = new Div(user, signOut);
        footer.addClassName("bok-nav-footer");
        Div drawer = new Div(Bok.brand(), activitySelector, navigation, footer);
        drawer.addClassName("bok-nav");
        addToDrawer(drawer);

        // on narrow screens a top bar with the menu button replaces the side navigation
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel(getTranslation("navigation.menu"));
        Div topBar = new Div(toggle, Bok.brand());
        topBar.addClassName("bok-topbar");
        addToNavbar(topBar);
        setPrimarySection(Section.DRAWER);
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

        navigation.removeAll();
        navigation.add(item(getTranslation("navigation.overview"), DashboardView.class, VaadinIcon.HOME_O));
        if (authenticationContext.hasRole("PLATFORM_HOST")) {
            navigation.add(item(getTranslation("platform.activity-registration-requests"),
                    DecideActivityRegistrationRequestsView.class, VaadinIcon.INBOX));
            navigation.add(item(getTranslation("platform.create-activity"), CreateActivityView.class,
                    VaadinIcon.PLUS_CIRCLE_O));
            navigation.add(item(getTranslation("platform.appoint-primary"), AppointPrimarySupervisorView.class,
                    VaadinIcon.USER_STAR));
            navigation.add(item(getTranslation("platform.create-user-account"), CreateUserAccountView.class,
                    VaadinIcon.USER_CARD));
        }
        // UC-036 step 1: the Privacy Information is also reached from the operational application
        navigation.add(item(getTranslation("navigation.privacy"), PrivacyView.class, VaadinIcon.SHIELD));
        // design system Navigation: the current item is marked
        String path = event.getLocation().getPath();
        navigation.getChildren().map(RouterLink.class::cast).forEach(link -> {
            boolean currentPage = link.getHref().equals(path);
            link.getElement().setAttribute("highlight", currentPage);
            if (currentPage) {
                link.getElement().setAttribute("aria-current", "page");
            }
            else {
                link.getElement().removeAttribute("aria-current");
            }
        });
        user.removeAll();
        staffUser.ifPresent(signedIn -> user.add(new Span(signedIn.name()), new Span(signedIn.email())));
        user.getChildren().findFirst().ifPresent(name -> name.getElement().setAttribute("class", "bok-nav-name"));
    }

    private static RouterLink item(String label, Class<? extends com.vaadin.flow.component.Component> view,
            VaadinIcon icon) {
        RouterLink item = new RouterLink(label, view);
        item.getElement().insertChild(0, icon.create().getElement());
        item.addClassName("bok-nav-item");
        return item;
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
