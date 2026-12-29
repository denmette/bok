package dev.casteels.baropkamp.booking.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import dev.casteels.baropkamp.booking.ActivityRegistrationRequestService;
import dev.casteels.baropkamp.booking.InvalidPlannedDatesException;
import dev.casteels.baropkamp.booking.SubmitActivityRegistrationRequest;
import dev.casteels.baropkamp.booking.SubmitOutcome;
import dev.casteels.baropkamp.ui.Bok;
import java.util.Optional;

/**
 * UC-001 Submit Activity Registration Request, on the public website.
 */
@Route("aanvragen")
@AnonymousAllowed
public class ActivityRegistrationRequestView extends VerticalLayout implements HasDynamicTitle {

    private final ActivityRegistrationRequestService service;
    private final ActivityRegistrationRequestForm form;
    private final Paragraph result = new Paragraph();

    public ActivityRegistrationRequestView(ActivityRegistrationRequestService service) {
        this.service = service;
        this.form = new ActivityRegistrationRequestForm(service::today);
        Button submit = new Button(getTranslation("activity-registration-request.submit"), event -> submit());
        submit.addThemeVariants(ButtonVariant.PRIMARY);
        result.setId("activity-registration-request-result");

        setPadding(false);
        setSpacing(false);
        addClassNames("bok-auth", "bok-public");
        Paragraph intro = new Paragraph(getTranslation("activity-registration-request.intro"));
        intro.addClassName("bok-lead");
        add(Bok.brand(), Bok.card(new H1(getTranslation("activity-registration-request.title")), intro, form,
                result, Bok.actions(submit)));
    }

    private void submit() {
        Optional<SubmitActivityRegistrationRequest> details = form.details();
        if (details.isEmpty()) {
            // UC-001 A2: every refused detail is marked at once, nothing is stored or sent
            result.setText("");
            return;
        }
        SubmitActivityRegistrationRequest request = details.get();
        try {
            SubmitOutcome outcome = service.submitPublic(request);
            if (outcome == SubmitOutcome.CONFIRMATION_SENT) {
                result.setText(getTranslation("activity-registration-request.sent", request.contactEmail().strip()));
                form.clear();
            }
            else {
                // UC-001 A4: nothing is stored; the Requester can submit again
                result.setText(getTranslation("activity-registration-request.not-sent"));
            }
        }
        catch (InvalidPlannedDatesException ex) {
            // the day changed between the check of the form and the check of the service
            form.validate();
            result.setText("");
        }
    }

    @Override
    public String getPageTitle() {
        return getTranslation("activity-registration-request.title");
    }
}
