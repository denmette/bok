package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import dev.casteels.baropkamp.account.PasswordSignIn;
import dev.casteels.baropkamp.account.SignInOutcome;
import dev.casteels.baropkamp.account.SignInService;
import dev.casteels.baropkamp.security.StaffUserSession;

/**
 * UC-011 Sign In, with a password and a second factor.
 */
@Route("sign-in")
@AnonymousAllowed
public class SignInView extends VerticalLayout implements HasDynamicTitle {

    private final SignInService signInService;
    private final Browser browser;

    private final EmailField email = new EmailField();
    private final PasswordField password = new PasswordField();
    private final TextField secondFactor = new TextField();
    private final Paragraph result = new Paragraph();

    public SignInView(SignInService signInService, Browser browser) {
        this.signInService = signInService;
        this.browser = browser;

        email.setLabel(getTranslation("sign-in.email"));
        email.setI18n(new EmailField.EmailFieldI18n()
                .setPatternErrorMessage(getTranslation("sign-in.email-invalid")));
        password.setLabel(getTranslation("sign-in.password"));
        secondFactor.setLabel(getTranslation("sign-in.second-factor"));
        secondFactor.getElement().setAttribute("autocomplete", "one-time-code");
        result.setId("sign-in-result");

        Button signIn = new Button(getTranslation("sign-in.submit"), event -> signIn());
        signIn.addThemeVariants(ButtonVariant.PRIMARY);
        add(new H1(getTranslation("sign-in.title")), new FormLayout(email, password, secondFactor), signIn, result);
    }

    private void signIn() {
        String entered = email.getValue() == null ? "" : email.getValue().strip();
        // UC-011 A11: A missing, invalid or too long email address is marked; no password is checked.
        if (entered.isEmpty() || entered.length() > 254
                || new EmailValidator("").apply(entered, null).isError()) {
            email.setInvalid(true);
            email.setErrorMessage(getTranslation("sign-in.email-invalid"));
            result.setText("");
            return;
        }
        email.setInvalid(false);
        SignInOutcome outcome = signInService.signInWithPassword(new PasswordSignIn(entered, password.getValue(),
                secondFactor.getValue(), browser.deviceIdentifier().orElse(null), browser.userAgent()));
        password.clear();
        secondFactor.clear();
        switch (outcome) {
            // UC-011 BR-005: The same message whatever was wrong, and whether or not the account exists.
            case SignInOutcome.Failed failed -> result.setText(getTranslation("sign-in.failed"));
            case SignInOutcome.Blocked blocked -> result.setText(getTranslation("sign-in.blocked"));
            case SignInOutcome.SignedIn signedIn -> signedIn(signedIn);
        }
    }

    private void signedIn(SignInOutcome.SignedIn signedIn) {
        StaffUserSession.signIn(signedIn.staffUser());
        // UC-011 BR-006: The browser keeps its identifier for another year.
        browser.storeDeviceIdentifier(signedIn.deviceIdentifier());
        if (signedIn.selectedActivity().isPresent()) {
            StaffUserSession.select(signedIn.selectedActivity().get());
            UI.getCurrent().navigate(DashboardView.class);
        }
        else if (!signedIn.activitiesToChoose().isEmpty()) {
            // UC-011 A9: several Activities and none selected last
            StaffUserSession.askToChoose(signedIn.activitiesToChoose());
            UI.getCurrent().navigate(ChooseActivityView.class);
        }
        else {
            StaffUserSession.askToChoose(java.util.List.of());
            UI.getCurrent().navigate(DashboardView.class);
        }
    }

    @Override
    public String getPageTitle() {
        return getTranslation("sign-in.title");
    }
}
