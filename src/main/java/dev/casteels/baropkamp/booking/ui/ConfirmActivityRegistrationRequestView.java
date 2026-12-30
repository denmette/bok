package dev.casteels.baropkamp.booking.ui;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import dev.casteels.baropkamp.booking.ActivityRegistrationRequestService;
import dev.casteels.baropkamp.ui.Bok;

/**
 * UC-001 steps 6–7 and A3: the confirmation link of an Activity Registration Request.
 */
@Route("activity-registration-request/confirm")
@AnonymousAllowed
public class ConfirmActivityRegistrationRequestView extends VerticalLayout
        implements HasUrlParameter<String>, HasDynamicTitle {

    private final ActivityRegistrationRequestService service;
    private final Paragraph result = new Paragraph();

    public ConfirmActivityRegistrationRequestView(ActivityRegistrationRequestService service) {
        this.service = service;
        result.setId("confirm-activity-registration-request-result");
        setPadding(false);
        setSpacing(false);
        addClassNames("bok-auth", "bok-public");
        // NFR-008: a screen without a layout is the main landmark itself
        getElement().setAttribute("role", "main");
        add(Bok.brand(), Bok.card(new H1(getTranslation("activity-registration-request.confirm-title")), result));
    }

    @Override
    public void setParameter(BeforeEvent event, String token) {
        if (service.confirm(token)) {
            result.setText(getTranslation("activity-registration-request.confirmed"));
        }
        else {
            // UC-001 A3: an expired or used link changes nothing
            result.setText(getTranslation("activity-registration-request.link-invalid"));
        }
    }

    @Override
    public String getPageTitle() {
        return getTranslation("activity-registration-request.confirm-title");
    }
}
