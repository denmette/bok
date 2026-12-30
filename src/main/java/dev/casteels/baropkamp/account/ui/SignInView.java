package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.WrappedSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.server.auth.NavigationAccessControl;
import dev.casteels.baropkamp.account.PasskeyChallenge;
import dev.casteels.baropkamp.account.PasswordSignIn;
import dev.casteels.baropkamp.account.PendingSecondFactor;
import dev.casteels.baropkamp.account.SignInOutcome;
import dev.casteels.baropkamp.account.SignInService;
import dev.casteels.baropkamp.ui.Bok;
import java.util.Optional;

/**
 * UC-011 Sign In: the email address first, with Passkey autofill, then the same screen for every address with
 * the Passkey and the password, and the code of the Second Factor when the password has one; also the screen
 * UC-045 Sign Out ends on.
 */
@Route("sign-in")
@AnonymousAllowed
public class SignInView extends VerticalLayout implements HasDynamicTitle, BeforeEnterObserver {

    /** The query parameter of the logout success URL (UC-045 step 3). */
    public static final String SIGNED_OUT = "signed-out";

    private final SignInService signInService;
    private final BrowserDevice device;
    private final SignInMarker signInMarker;
    private final PasskeyDevice passkeyDevice;

    private final EmailField email = new EmailField();
    private final PasswordField password = new PasswordField();
    private final TextField code = CodeFields.verificationCode();
    private final TextField recoveryCode = CodeFields.recoveryCode();
    private final Paragraph signedOut = new Paragraph();
    private final Paragraph result = new Paragraph();
    private final Div step = new Div();
    private PendingSecondFactor pending;

    public SignInView(SignInService signInService, BrowserDevice device, SignInMarker signInMarker,
            PasskeyDevice passkeyDevice) {
        this.signInService = signInService;
        this.device = device;
        this.signInMarker = signInMarker;
        this.passkeyDevice = passkeyDevice;

        email.setLabel(getTranslation("sign-in.email"));
        email.setI18n(new EmailField.EmailFieldI18n()
                .setPatternErrorMessage(getTranslation("sign-in.email-invalid")));
        // UC-011 step 2: Passkey autofill on the email field (WebAuthn conditional mediation)
        email.getElement().setAttribute("autocomplete", "username webauthn");
        CodeFields.currentPassword(password);
        password.setLabel(getTranslation("sign-in.password"));
        signedOut.setId("signed-out-message");
        result.setId("sign-in-result");
        step.addClassName("bok-sign-in-step");
        setPadding(false);
        setSpacing(false);
        addClassName("bok-auth");
        add(Bok.brand(), Bok.card(new H1(getTranslation("sign-in.title")), Bok.alert(Bok.Alert.INFO, signedOut),
                Bok.alert(Bok.Alert.DANGER, result), step));
        showEmailStep();
        offerPasskeyAutofill();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation().getQueryParameters().getParameters().containsKey(SIGNED_OUT)) {
            // UC-045 step 3
            signedOut.setText(getTranslation("sign-out.signed-out"));
        }
        else if (signInMarker.signedInHere() && StaffUserSession.staffUser().isEmpty()) {
            // UC-045 A1: the session ended after 30 minutes without an action
            signedOut.setText(getTranslation("sign-out.inactive"));
            signInMarker.forgetSignedIn();
        }
    }

    // UC-011 step 2: the email address first
    private void showEmailStep() {
        pending = null;
        password.clear();
        Button next = new Button(getTranslation("sign-in.continue"), event -> {
            if (validEmail()) {
                showMethodsStep();
            }
        });
        next.addThemeVariants(ButtonVariant.PRIMARY);
        next.addClickShortcut(com.vaadin.flow.component.Key.ENTER);
        step.removeAll();
        step.add(email, next);
    }

    // UC-011 BR-010: the same screen for every address, the Passkey (step 3) and the password (A2 step 1)
    private void showMethodsStep() {
        Button passkey = new Button(getTranslation("sign-in.passkey"), event -> signInWithPasskey());
        Button signIn = new Button(getTranslation("sign-in.submit"), event -> signIn());
        signIn.addThemeVariants(ButtonVariant.PRIMARY);
        signIn.addClickShortcut(com.vaadin.flow.component.Key.ENTER);
        step.removeAll();
        step.add(email, passkey, password, signIn);
        password.focus();
    }

    // UC-011 BR-010: the device offers its own Passkeys in the autofill, whatever address is entered
    private void offerPasskeyAutofill() {
        PasskeyChallenge challenge = signInService.startPasskeySignIn();
        // an offer that ends without a choice signs nobody in and shows nothing
        passkeyDevice.autofill(challenge.optionsJson(),
                answer -> answer.ifPresent(credential -> passkeyAnswered(challenge, answer)));
    }

    // UC-011 step 4: the Staff User confirms the Passkey on the device
    private void signInWithPasskey() {
        signedOut.setText("");
        PasskeyChallenge challenge = signInService.startPasskeySignIn();
        passkeyDevice.confirm(challenge.optionsJson(), answer -> passkeyAnswered(challenge, answer));
    }

    // UC-011 steps 4-5, for the Passkey chosen with the button or from the autofill
    private void passkeyAnswered(PasskeyChallenge challenge, Optional<String> answer) {
        SignInOutcome outcome = answer
                .map(credential -> signInService.signInWithPasskey(challenge, credential,
                        device.deviceIdentifier().orElse(null), device.userAgent()))
                // UC-011 A8: the Staff User did not confirm the Passkey
                .orElseGet(SignInOutcome.NotConfirmed::new);
        handle(outcome);
        if (!(outcome instanceof SignInOutcome.SignedIn)) {
            // UC-011 A4, A8: back at step 2, where the autofill is offered again
            offerPasskeyAutofill();
        }
    }

    // UC-011 A11: A missing, invalid or too long email address is marked; no password is checked.
    private boolean validEmail() {
        signedOut.setText("");
        String entered = enteredEmail();
        if (entered.isEmpty() || entered.length() > 254
                || new EmailValidator("").apply(entered, null).isError()) {
            email.setInvalid(true);
            email.setErrorMessage(getTranslation("sign-in.email-invalid"));
            result.setText("");
            return false;
        }
        email.setInvalid(false);
        return true;
    }

    private String enteredEmail() {
        return email.getValue() == null ? "" : email.getValue().strip();
    }

    // UC-011 A2 step 3
    private void showCodeStep(PendingSecondFactor pendingSecondFactor) {
        pending = pendingSecondFactor;
        code.clear();
        Button confirm = new Button(getTranslation("sign-in.submit"), event -> confirmCode());
        confirm.addThemeVariants(ButtonVariant.PRIMARY);
        confirm.addClickShortcut(com.vaadin.flow.component.Key.ENTER);
        // UC-011 A14: "Herstelcode gebruiken" in place of the verification code
        Button useRecoveryCode = new Button(getTranslation("sign-in.use-recovery-code"),
                event -> showRecoveryCodeStep());
        step.removeAll();
        step.add(CodeFields.hiddenUsername(enteredEmail()), code, confirm, useRecoveryCode);
        code.focus();
    }

    // UC-011 A14 step 1: a Recovery Code with the label "Herstelcode"
    private void showRecoveryCodeStep() {
        result.setText("");
        recoveryCode.clear();
        Button confirm = new Button(getTranslation("sign-in.submit"), event -> confirmRecoveryCode());
        confirm.addThemeVariants(ButtonVariant.PRIMARY);
        confirm.addClickShortcut(com.vaadin.flow.component.Key.ENTER);
        step.removeAll();
        step.add(CodeFields.hiddenUsername(enteredEmail()), recoveryCode, confirm);
        recoveryCode.focus();
    }

    private void confirmRecoveryCode() {
        SignInOutcome outcome = signInService.signInWithRecoveryCode(pending, recoveryCode.getValue(),
                device.deviceIdentifier().orElse(null), device.userAgent());
        recoveryCode.clear();
        // UC-011 A3 step 2: after a wrong Recovery Code, A2 step 3 asks for the code again
        if (outcome instanceof SignInOutcome.Failed) {
            showCodeStep(pending);
        }
        handle(outcome);
    }

    // UC-011 A2 step 1: the password for the email address entered in step 2
    private void signIn() {
        if (!validEmail()) {
            return;
        }
        SignInOutcome outcome = signInService.signInWithPassword(new PasswordSignIn(enteredEmail(),
                password.getValue(), device.deviceIdentifier().orElse(null), device.userAgent()));
        password.clear();
        handle(outcome);
    }

    private void confirmCode() {
        SignInOutcome outcome = signInService.signInWithSecondFactor(pending, code.getValue(),
                device.deviceIdentifier().orElse(null), device.userAgent());
        code.clear();
        handle(outcome);
    }

    private void handle(SignInOutcome outcome) {
        switch (outcome) {
            case SignInOutcome.Failed failed -> {
                // UC-011 BR-005: The same message whatever was wrong, and whether or not the account exists.
                // UC-011 A3 step 2: after a wrong code, the code is asked for again.
                result.setText(getTranslation("sign-in.failed"));
            }
            case SignInOutcome.NotConfirmed notConfirmed -> {
                // UC-011 A8 step 2: back to the sign-in methods
                result.setText(getTranslation("sign-in.not-completed"));
                showEmailStep();
            }
            case SignInOutcome.Blocked blocked -> {
                // UC-011 A7 step 3: back to the sign-in methods
                result.setText(getTranslation("sign-in.blocked"));
                showEmailStep();
            }
            case SignInOutcome.SecondFactorRequired required -> {
                result.setText("");
                showCodeStep(required.pending());
            }
            case SignInOutcome.SignedIn signedIn -> signedIn(signedIn);
        }
    }

    private void signedIn(SignInOutcome.SignedIn signedIn) {
        if (signedIn.secondFactorRequired()) {
            // UC-011 A13: nothing of the application before the Second Factor is set up
            StaffUserSession.signInUntilSecondFactor(signedIn.staffUser());
        }
        else {
            StaffUserSession.signIn(signedIn.staffUser());
        }
        // UC-011 BR-006: The browser keeps its identifier for another year.
        device.storeDeviceIdentifier(signedIn.deviceIdentifier());
        signInMarker.markSignedIn();
        if (signedIn.selectedActivity().isPresent()) {
            StaffUserSession.select(signedIn.selectedActivity().get());
        }
        else {
            // UC-011 A9 with several Activities to choose from, A6 without any
            StaffUserSession.askToChoose(signedIn.activitiesToChoose());
        }
        // UC-011 A13: the setup of a Second Factor without "Later", before anything else
        if (signedIn.secondFactorRequired()) {
            UI.getCurrent().navigate(SetUpSecondFactorView.class);
        }
        // UC-011 A12: the reminder comes before the dashboard, the message of A6 and the choice of A9
        else if (signedIn.secondFactorReminder()) {
            UI.getCurrent().navigate(SecondFactorReminderView.class);
        }
        else {
            confirmationLinkOpenedSignedOut().ifPresentOrElse(link -> UI.getCurrent().navigate(link),
                    () -> UI.getCurrent().navigate(DashboardView.class));
        }
    }

    // UC-048 BR-005: a confirmation link opened signed out asks for the sign-in first and then confirms
    private static Optional<String> confirmationLinkOpenedSignedOut() {
        WrappedSession session = VaadinSession.getCurrent().getSession();
        Object path = session == null ? null : session.getAttribute(NavigationAccessControl.SESSION_STORED_REDIRECT);
        if (path instanceof String link && link.startsWith(ConfirmEmailChangeView.ROUTE + "/")) {
            session.removeAttribute(NavigationAccessControl.SESSION_STORED_REDIRECT);
            return Optional.of(link);
        }
        return Optional.empty();
    }

    @Override
    public String getPageTitle() {
        return getTranslation("sign-in.title");
    }
}
