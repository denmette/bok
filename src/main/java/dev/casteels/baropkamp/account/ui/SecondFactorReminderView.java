package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

/**
 * UC-011 A12: the reminder to set up a Second Factor after a password sign-in without one (BR-009).
 */
@Route(value = "second-factor-reminder", layout = MainLayout.class)
@PermitAll
public class SecondFactorReminderView extends VerticalLayout implements HasDynamicTitle {

    public SecondFactorReminderView() {
        Paragraph reminder = new Paragraph(getTranslation("second-factor.reminder"));
        reminder.setId("second-factor-reminder");
        Button setUp = new Button(getTranslation("second-factor.set-up-now"),
                click -> UI.getCurrent().navigate(SetUpSecondFactorView.class));
        setUp.addThemeVariants(ButtonVariant.PRIMARY);
        // UC-011 BR-009: "Later" goes on to what the sign-in would show without the reminder
        Button later = new Button(getTranslation("second-factor.later"),
                click -> UI.getCurrent().navigate(DashboardView.class));
        add(new H1(getTranslation("second-factor.title")), reminder, new HorizontalLayout(setUp, later));
    }

    @Override
    public String getPageTitle() {
        return getTranslation("second-factor.title");
    }
}
