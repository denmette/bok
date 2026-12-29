package dev.casteels.baropkamp.booking.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.Route;
import dev.casteels.baropkamp.account.SignedInStaffUser;
import dev.casteels.baropkamp.account.ui.MainLayout;
import dev.casteels.baropkamp.account.ui.StaffUserSession;
import dev.casteels.baropkamp.booking.ActivityRegistrationRequestService;
import dev.casteels.baropkamp.booking.InvalidPlannedDatesException;
import dev.casteels.baropkamp.booking.SubmitActivityRegistrationRequest;
import dev.casteels.baropkamp.booking.SubmitOutcome;
import dev.casteels.baropkamp.ui.Bok;
import jakarta.annotation.security.PermitAll;
import java.util.Optional;

/**
 * UC-001 A1 Submit Activity Registration Request, from the operational application.
 */
@Menu(title = "activity-registration-request.title", order = 5, icon = "vaadin:calendar-envelope")
@Route(value = "activity-registration-requests/new", layout = MainLayout.class)
// UC-001 BR-006: Any signed-in Staff User may submit a request in the application.
@PermitAll
public class SubmitActivityRegistrationRequestInApplicationView extends VerticalLayout implements HasDynamicTitle {

    private final ActivityRegistrationRequestService service;
    private final ActivityRegistrationRequestForm form;
    private final Paragraph result = new Paragraph();
    private final SignedInStaffUser staffUser;

    public SubmitActivityRegistrationRequestInApplicationView(ActivityRegistrationRequestService service) {
        this.service = service;
        this.form = new ActivityRegistrationRequestForm(service::today);
        this.staffUser = StaffUserSession.staffUser()
                .orElseThrow(() -> new IllegalStateException("No signed-in Staff User"));
        // UC-001 BR-006: The proposed Supervisor and the contact email address come from the User Account.
        form.prefill(staffUser.name(), staffUser.email());
        Button submit = new Button(getTranslation("activity-registration-request.submit"), event -> submit());
        submit.addThemeVariants(ButtonVariant.PRIMARY);
        result.setId("activity-registration-request-result");
        add(new H1(getTranslation("activity-registration-request.title")),
                Bok.card(form, result, Bok.actions(submit)));
    }

    private void submit() {
        Optional<SubmitActivityRegistrationRequest> details = form.details();
        if (details.isEmpty()) {
            // UC-001 A1 step 3: every refused detail is marked as in A2, nothing is stored or sent
            result.setText("");
            return;
        }
        SubmitActivityRegistrationRequest request = details.get();
        try {
            SubmitOutcome outcome = service.submitInApplication(staffUser.userAccountId(), staffUser.email(),
                    request);
            result.setText(switch (outcome) {
                case SUBMITTED -> getTranslation("activity-registration-request.submitted");
                case CONFIRMATION_SENT -> getTranslation("activity-registration-request.sent",
                        request.contactEmail().strip());
                // UC-001 A4: nothing is stored; the Staff User can submit again
                case CONFIRMATION_NOT_SENT -> getTranslation("activity-registration-request.not-sent");
            });
            if (outcome != SubmitOutcome.CONFIRMATION_NOT_SENT) {
                form.clear();
                form.prefill(staffUser.name(), staffUser.email());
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
