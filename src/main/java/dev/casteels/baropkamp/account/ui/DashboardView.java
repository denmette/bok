package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.Route;
import dev.casteels.baropkamp.account.SecondFactorService;
import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.security.StaffUserSession;
import dev.casteels.baropkamp.ui.Bok;
import jakarta.annotation.security.PermitAll;
import java.util.Optional;

/**
 * UC-011 step 7: the dashboard of the Selected Activity, or A6 when no Activity is assigned yet.
 */
@Menu(title = "navigation.overview", order = 0, icon = "vaadin:home-o")
@Route(value = "app", layout = MainLayout.class)
@PermitAll
public class DashboardView extends VerticalLayout implements HasDynamicTitle, BeforeEnterObserver {

    private final SecondFactorService secondFactorService;

    /** The Platform Host use cases (NFR-015, UC-011 A6) are offered in the navigation of {@link MainLayout}. */
    public DashboardView(SecondFactorService secondFactorService) {
        this.secondFactorService = secondFactorService;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (StaffUserSession.selectedActivity().isEmpty() && !StaffUserSession.activitiesToChoose().isEmpty()) {
            // UC-011 A9: no dashboard until an Activity is chosen
            event.forwardTo(ChooseActivityView.class);
            return;
        }
        removeAll();
        setPadding(false);
        setSpacing(false);
        addClassName("bok-page");
        Optional<ActivityOfStaffUser> selected = StaffUserSession.selectedActivity();
        Span context = new Span(getTranslation("navigation.overview"));
        context.addClassName("bok-context");
        Div head = new Div(context);
        head.addClassName("bok-page-head");
        add(head);
        if (selected.isPresent()) {
            head.add(new H1(selected.get().name()));
        }
        else {
            // UC-011 A6: no role in any Activity yet
            Paragraph noActivity = new Paragraph(getTranslation("sign-in.no-activity"));
            noActivity.setId("no-activity");
            head.add(new H1(getTranslation("dashboard.title")));
            add(Bok.alert(Bok.Alert.INFO, noActivity));
        }
        if (StaffUserSession.staffUser()
                .filter(staffUser -> secondFactorService.canSetUp(staffUser.userAccountId())).isPresent()) {
            // UC-011 BR-009: the dashboard and the screen of A6 show that two-step verification is not enabled
            Paragraph notEnabled = new Paragraph(getTranslation("second-factor.not-enabled"));
            notEnabled.setId("second-factor-not-enabled");
            Button setUp = new Button(getTranslation("second-factor.set-up-now"),
                    click -> UI.getCurrent().navigate(SetUpSecondFactorView.class));
            add(Bok.alert(Bok.Alert.WARNING, notEnabled, setUp));
        }
    }

    @Override
    public String getPageTitle() {
        return StaffUserSession.selectedActivity().map(ActivityOfStaffUser::name)
                .orElse(getTranslation("dashboard.title"));
    }
}
