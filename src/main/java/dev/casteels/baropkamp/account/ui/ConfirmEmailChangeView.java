package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.Route;
import dev.casteels.baropkamp.account.EmailChangeOutcome;
import dev.casteels.baropkamp.account.EmailChangeService;
import dev.casteels.baropkamp.ui.Bok;
import jakarta.annotation.security.PermitAll;

/**
 * UC-048 A10 step 4 and A12: the confirmation link of a new email address. It needs a sign-in (BR-005): opened
 * signed out, the sign-in comes first and then this screen.
 */
@Route(value = ConfirmEmailChangeView.ROUTE, layout = MainLayout.class)
@PermitAll
public class ConfirmEmailChangeView extends VerticalLayout implements HasUrlParameter<String>, HasDynamicTitle {

    /** The path of the link in the confirmation email, before its token. */
    public static final String ROUTE = "account/email";

    private final EmailChangeService emailChangeService;
    private final BrowserDevice device;
    private final Paragraph result = new Paragraph();

    public ConfirmEmailChangeView(EmailChangeService emailChangeService, BrowserDevice device) {
        this.emailChangeService = emailChangeService;
        this.device = device;
        result.setId("email-change-result");
        setPadding(false);
        setSpacing(false);
        addClassName("bok-page");
        Div head = new Div(new H1(getTranslation("email-change.title")));
        head.addClassName("bok-page-head");
        add(head, Bok.card(result, Bok.actions(new Button(getTranslation("email-change.back"),
                click -> UI.getCurrent().navigate(ManageOwnUserAccountView.class)))));
    }

    @Override
    public void setParameter(BeforeEvent event, String token) {
        switch (emailChangeService.confirm(StaffUserSession.staffUser().orElseThrow(), token, device.userAgent())) {
            case EmailChangeOutcome.Changed changed -> {
                StaffUserSession.changed(changed.staffUser());
                result.setText(getTranslation("email-change.changed", changed.staffUser().email()));
            }
            // UC-048 A12: the email address stays, and the screen shows why (BR-005)
            case EmailChangeOutcome.Refused refused ->
                    result.setText(getTranslation("email-change." + refused.reason().name()));
        }
    }

    @Override
    public String getPageTitle() {
        return getTranslation("email-change.title");
    }
}
