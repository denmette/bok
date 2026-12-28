package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import dev.casteels.baropkamp.account.SelectedActivityService;
import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.security.StaffUserSession;
import jakarta.annotation.security.PermitAll;

/**
 * UC-011 A9: the Staff User chooses one of several Activities.
 */
@Route(value = "choose-activity", layout = MainLayout.class)
@PermitAll
public class ChooseActivityView extends VerticalLayout implements HasDynamicTitle, BeforeEnterObserver {

    private final SelectedActivityService selectedActivityService;
    private final AuthenticationContext authenticationContext;

    public ChooseActivityView(SelectedActivityService selectedActivityService, AuthenticationContext authenticationContext) {
        this.selectedActivityService = selectedActivityService;
        this.authenticationContext = authenticationContext;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        removeAll();
        add(new H1(getTranslation("choose-activity.title")));
        for (ActivityOfStaffUser activity : StaffUserSession.activitiesToChoose()) {
            add(new Button(activity.name(), click -> choose(activity)));
        }
        if (authenticationContext.hasRole("PLATFORM_HOST")) {
            // UC-011 A9: a Platform Host keeps the platform functions until the choice
            add(new RouterLink(getTranslation("platform.create-user-account"), CreateUserAccountView.class));
        }
    }

    private void choose(ActivityOfStaffUser activity) {
        long staffUser = StaffUserSession.staffUser().orElseThrow().userAccountId();
        StaffUserSession.select(selectedActivityService.select(staffUser, activity.id()));
        UI.getCurrent().navigate(DashboardView.class);
    }

    @Override
    public String getPageTitle() {
        return getTranslation("choose-activity.title");
    }
}
