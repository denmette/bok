package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Nav;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;
import com.vaadin.flow.spring.security.AuthenticationContext;
import dev.casteels.baropkamp.account.SelectedActivityService;
import dev.casteels.baropkamp.account.SignedInStaffUser;
import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.ui.Bok;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The frame of every screen after sign-in: the activity selector (UC-016) and "Afmelden" (UC-045).
 */
@PermitAll
public class MainLayout extends AppLayout implements AfterNavigationObserver, BeforeEnterObserver {

    private final SelectedActivityService selectedActivityService;
    private final AuthenticationContext authenticationContext;
    private final SignInMarker signInMarker;

    private final Select<ActivityOfStaffUser> activitySelector = new Select<>();
    private final Div navigation = new Div();
    // UC-048 step 1: the signed-in Staff User, with the initials, opens "Mijn account"
    private final RouterLink user = new RouterLink();
    private boolean updating;

    public MainLayout(SelectedActivityService selectedActivityService, AuthenticationContext authenticationContext,
            SignInMarker signInMarker) {
        this.selectedActivityService = selectedActivityService;
        this.authenticationContext = authenticationContext;
        this.signInMarker = signInMarker;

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
        user.setRoute(ManageOwnUserAccountView.class);
        // NFR-008: the name and email address it shows are its accessible name; the title says where it leads
        user.getElement().setAttribute("title", getTranslation("navigation.account"));
        Div footer = new Div(user, signOut);
        footer.addClassName("bok-nav-footer");
        // NFR-008: the side navigation is a landmark of its own
        Nav drawer = new Nav(Bok.brand(), activitySelector, navigation, footer);
        drawer.getElement().setAttribute("aria-label", getTranslation("navigation.menu"));
        drawer.addClassName("bok-nav");
        addToDrawer(drawer);

        // on narrow screens a top bar with the menu button replaces the side navigation
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel(getTranslation("navigation.menu"));
        Header topBar = new Header(toggle, Bok.brand());
        topBar.addClassName("bok-topbar");
        addToNavbar(topBar);
        setPrimarySection(Section.DRAWER);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // UC-011 A13 step 2: until the Second Factor is set up, nothing but its setup is shown
        if (StaffUserSession.secondFactorRequired()
                && !SetUpSecondFactorView.class.equals(event.getNavigationTarget())) {
            event.forwardTo(SetUpSecondFactorView.class);
        }
    }

    // NFR-008: the screen itself is the main landmark
    @Override
    public void showRouterLayoutContent(HasElement content) {
        super.showRouterLayoutContent(content);
        if (content != null) {
            content.getElement().setAttribute("role", "main");
        }
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        // UC-011 A13 step 2: no Activity and no navigation while the Second Factor is not set up
        boolean secondFactorRequired = StaffUserSession.secondFactorRequired();
        Optional<SignedInStaffUser> staffUser = StaffUserSession.staffUser();
        List<ActivityOfStaffUser> activities = secondFactorRequired ? List.<ActivityOfStaffUser>of() : staffUser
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
        // each view declares its own menu entry (@Menu); only the views the Staff User may open are listed
        // grouped by who may open the view: everyone signed in, then one section per role, public pages last
        Map<String, List<MenuEntry>> sections = new LinkedHashMap<>();
        sections.put("", new ArrayList<>());
        for (MenuEntry entry : secondFactorRequired ? List.<MenuEntry>of() : MenuConfiguration.getMenuEntries()) {
            sections.computeIfAbsent(section(entry), key -> new ArrayList<>()).add(entry);
        }
        List<MenuEntry> publicPages = sections.remove(PUBLIC);
        if (publicPages != null) {
            sections.put(PUBLIC, publicPages);
        }
        sections.forEach((section, entries) -> {
            if (!section.isEmpty() && !section.equals(PUBLIC) && !entries.isEmpty()) {
                Span heading = new Span(getTranslation("navigation.section." + section));
                heading.addClassName("bok-nav-section");
                navigation.add(heading);
            }
            entries.forEach(entry -> navigation.add(item(getTranslation(entry.title()), entry.menuClass(), entry.icon())));
        });
        // design system Navigation: the current item is marked
        String path = event.getLocation().getPath();
        navigation.getChildren().filter(RouterLink.class::isInstance).map(RouterLink.class::cast).forEach(link -> {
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
        staffUser.ifPresent(signedIn -> {
            Avatar avatar = new Avatar(signedIn.name());
            Span name = new Span(signedIn.name());
            name.addClassName("bok-nav-name");
            Div text = new Div(name, new Span(signedIn.email()));
            text.addClassName("bok-nav-user-text");
            user.add(avatar, text);
        });
        // UC-011 A13 step 2: no navigation, so no link to "Mijn account", until the Second Factor is set up
        user.setVisible(!secondFactorRequired);
        boolean onAccount = user.getHref().equals(path);
        user.getElement().setAttribute("highlight", onAccount);
        if (onAccount) {
            user.getElement().setAttribute("aria-current", "page");
        }
        else {
            user.getElement().removeAttribute("aria-current");
        }
    }

    private static final String PUBLIC = "public";

    private static String section(MenuEntry entry) {
        Class<?> view = entry.menuClass();
        if (view.isAnnotationPresent(AnonymousAllowed.class)) {
            return PUBLIC;
        }
        RolesAllowed roles = view.getAnnotation(RolesAllowed.class);
        return roles == null ? "" : String.join("-", roles.value());
    }

    private static RouterLink item(String label, Class<? extends com.vaadin.flow.component.Component> view,
            String icon) {
        RouterLink item = new RouterLink(label, view);
        item.getElement().insertChild(0, new Icon(icon).getElement());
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
        signInMarker.forgetSignedIn();
        authenticationContext.logout();
    }
}
