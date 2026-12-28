package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.security.StaffUserSession;
import jakarta.annotation.security.PermitAll;
import java.util.Optional;

/**
 * UC-011 step 7: the dashboard of the Selected Activity, or A6 when no Activity is assigned yet.
 */
@Route("")
@PermitAll
public class DashboardView extends VerticalLayout implements HasDynamicTitle, BeforeEnterObserver {

    private final AuthenticationContext authenticationContext;

    public DashboardView(AuthenticationContext authenticationContext) {
        this.authenticationContext = authenticationContext;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (StaffUserSession.selectedActivity().isEmpty() && !StaffUserSession.activitiesToChoose().isEmpty()) {
            // UC-011 A9: no dashboard until an Activity is chosen
            event.forwardTo(ChooseActivityView.class);
            return;
        }
        removeAll();
        Optional<ActivityOfStaffUser> selected = StaffUserSession.selectedActivity();
        if (selected.isPresent()) {
            add(new H1(selected.get().name()));
        }
        else {
            // UC-011 A6: no role in any Activity yet
            Paragraph noActivity = new Paragraph(getTranslation("sign-in.no-activity"));
            noActivity.setId("no-activity");
            add(new H1(getTranslation("dashboard.title")), noActivity);
        }
        if (authenticationContext.hasRole("PLATFORM_HOST")) {
            // UC-011 A6: a Platform Host also sees the platform functions
            add(new RouterLink(getTranslation("platform.create-user-account"), CreateUserAccountView.class));
        }
    }

    @Override
    public String getPageTitle() {
        return StaffUserSession.selectedActivity().map(ActivityOfStaffUser::name)
                .orElse(getTranslation("dashboard.title"));
    }
}
