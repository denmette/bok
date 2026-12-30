package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import dev.casteels.baropkamp.account.CompleteWithPasskey;
import dev.casteels.baropkamp.account.CompleteWithPassword;
import dev.casteels.baropkamp.account.CompletedWithPassword;
import dev.casteels.baropkamp.account.InvitationRefusedException;
import dev.casteels.baropkamp.account.InvitationService;
import dev.casteels.baropkamp.account.NewPasswordRefusedException;
import dev.casteels.baropkamp.account.OpenedInvitation;
import dev.casteels.baropkamp.account.PasskeyNameRefusedException;
import dev.casteels.baropkamp.account.PasskeyNotConfirmedException;
import dev.casteels.baropkamp.account.PasskeyRegistration;
import dev.casteels.baropkamp.account.SecondFactor;
import dev.casteels.baropkamp.account.SecondFactorRequiredException;
import dev.casteels.baropkamp.account.SecondFactorService;
import dev.casteels.baropkamp.account.SignInOutcome;
import dev.casteels.baropkamp.account.WrongVerificationCodeException;
import dev.casteels.baropkamp.ui.Bok;
import dev.casteels.baropkamp.ui.Toast;

/**
 * UC-010 Complete User Account, through the link of the Invitation, with a Passkey, or with a password and, when
 * set up, a Second Factor. The Identity Provider (OQ-219) is not offered yet.
 */
@Route("invitation")
@AnonymousAllowed
public class CompleteUserAccountView extends VerticalLayout implements HasUrlParameter<String>, HasDynamicTitle {

    private final InvitationService invitationService;
    private final SecondFactorService secondFactorService;
    private final BrowserDevice device;
    private final SignInMarker signInMarker;
    private final PasskeyDevice passkeyDevice;

    private final Paragraph result = new Paragraph();
    private final Div step = new Div();
    private final PasswordField password = NewPasswordField.create("sign-in.password");
    private final TextField code = CodeFields.verificationCode();
    private String token;
    private String email;
    private boolean secondFactorRequired;
    // UC-010 BR-004: the password and the secret are kept aside here until step 5
    private String chosenPassword;
    private String secret;

    public CompleteUserAccountView(InvitationService invitationService, SecondFactorService secondFactorService,
            BrowserDevice device, SignInMarker signInMarker, PasskeyDevice passkeyDevice) {
        this.invitationService = invitationService;
        this.secondFactorService = secondFactorService;
        this.device = device;
        this.signInMarker = signInMarker;
        this.passkeyDevice = passkeyDevice;
        result.setId("invitation-result");
        step.addClassName("bok-sign-in-step");
        setPadding(false);
        setSpacing(false);
        addClassName("bok-auth");
        // NFR-008: a screen without a layout is the main landmark itself
        getElement().setAttribute("role", "main");
        add(Bok.brand(), Bok.card(new H1(getTranslation("invitation.title")), Bok.alert(Bok.Alert.DANGER, result),
                step));
    }

    @Override
    public void setParameter(BeforeEvent event, String token) {
        this.token = token;
        // UC-010 step 2
        show(invitationService.open(token));
    }

    private void show(OpenedInvitation invitation) {
        chosenPassword = null;
        secret = null;
        step.removeAll();
        switch (invitation) {
            case OpenedInvitation.Valid valid -> {
                result.setText("");
                email = valid.email();
                secondFactorRequired = valid.secondFactorRequired();
                showSignInMethods(valid);
            }
            // UC-010 A3, A6: no name or email address, only the message
            case OpenedInvitation.NoLongerValid noLongerValid ->
                    result.setText(getTranslation("invitation.no-longer-valid"));
            // UC-010 A5
            case OpenedInvitation.Disabled disabled -> result.setText(getTranslation("invitation.disabled"));
        }
    }

    // UC-010 step 2: the Passkey (A1) and the password (A2 step 1); the Identity Provider is not offered yet
    private void showSignInMethods(OpenedInvitation.Valid invitation) {
        Paragraph name = new Paragraph(invitation.name());
        name.setId("invitation-name");
        Paragraph address = new Paragraph(invitation.email());
        address.setId("invitation-email");
        password.clear();
        password.setInvalid(false);
        Button next = new Button(getTranslation("invitation.next"), click -> choosePassword());
        next.addThemeVariants(ButtonVariant.PRIMARY);
        next.addClickShortcut(Key.ENTER);
        Button passkey = new Button(getTranslation("invitation.passkey"), click -> choosePasskey());
        step.add(name, address, passkey, password, next);
    }

    // UC-010 step 4: the device registers the Passkey; it is kept aside until step 5 (BR-004)
    private void choosePasskey() {
        PasskeyRegistration registration;
        try {
            registration = invitationService.startPasskey(token, device.userAgent());
        }
        catch (InvitationRefusedException ex) {
            show(ex.refusal());
            return;
        }
        passkeyDevice.register(registration.optionsJson(), answer -> answer.ifPresentOrElse(
                credential -> showPasskeyName(registration, credential), this::passkeyNotCompleted));
    }

    // UC-010 step 4: the suggested name of UC-048 BR-007, which the Staff User keeps or changes
    private void showPasskeyName(PasskeyRegistration registration, String credential) {
        TextField name = new TextField(getTranslation("account.passkey-name"));
        name.setValue(registration.suggestedName());
        name.setId("passkey-name");
        Button next = new Button(getTranslation("invitation.next"),
                click -> completeWithPasskey(registration, credential, name));
        next.addThemeVariants(ButtonVariant.PRIMARY);
        next.addClickShortcut(Key.ENTER);
        step.removeAll();
        step.add(name, next);
        name.focus();
    }

    // UC-010 A4: nothing stored, and the Staff User chooses again (step 3)
    private void passkeyNotCompleted() {
        Toast.error(getTranslation("sign-in.not-completed"));
    }

    // UC-010 steps 5 to 8
    private void completeWithPasskey(PasskeyRegistration registration, String credential, TextField name) {
        SignInOutcome.SignedIn signedIn;
        try {
            signedIn = invitationService.completeWithPasskey(new CompleteWithPasskey(token, registration,
                    credential, name.getValue(), device.deviceIdentifier().orElse(null), device.userAgent()));
        }
        catch (PasskeyNameRefusedException ex) {
            // UC-010 step 4: the invalid name is marked, and the Passkey stays aside (UC-048 BR-007)
            ManageOwnUserAccountView.markPasskeyName(name, ex);
            return;
        }
        catch (InvitationRefusedException ex) {
            // UC-010 A3: the Passkey kept aside is discarded
            show(ex.refusal());
            return;
        }
        catch (PasskeyNotConfirmedException ex) {
            passkeyNotCompleted();
            return;
        }
        signIn(signedIn);
    }

    private void choosePassword() {
        String value = password.getValue() == null ? "" : password.getValue();
        try {
            // UC-048 BR-004: at least 12 characters and not known from a data leak (UC-010 A2 step 1)
            invitationService.checkPassword(value);
        }
        catch (NewPasswordRefusedException ex) {
            NewPasswordField.markRefused(password, ex);
            return;
        }
        chosenPassword = value;
        password.clear();
        showSecondFactorSetUp();
    }

    // UC-010 A2 step 2: the setup of UC-046 steps 1 to 4
    private void showSecondFactorSetUp() {
        secret = secondFactorService.newSecret();
        step.removeAll();
        Image qrCode = new Image(SetUpSecondFactorView.qrCode(SecondFactor.keyUri(secret, email)),
                getTranslation("second-factor.qr-code"));
        qrCode.setId("second-factor-qr-code");
        Span secretText = new Span(secret.replaceAll("(.{4})(?!$)", "$1 "));
        secretText.setId("second-factor-secret");
        secretText.addClassName("bok-secret");
        Paragraph instruction = new Paragraph(getTranslation("second-factor.instruction"));
        Paragraph help = new Paragraph(getTranslation("second-factor.help"));
        help.addClassName("bok-help");
        code.clear();
        code.setInvalid(false);
        Button enable = new Button(getTranslation("second-factor.enable"), click -> enable());
        enable.addThemeVariants(ButtonVariant.PRIMARY);
        // UC-010 A2 step 3: "Later" forgets the secret, as UC-046 A2
        Button later = new Button(getTranslation("second-factor.later"), click -> {
            secret = null;
            complete();
        });
        Div secretColumn = new Div(secretText, help);
        secretColumn.addClassName("bok-setup-secret");
        Div setup = new Div(qrCode, secretColumn);
        setup.addClassName("bok-setup");
        step.add(new H2(getTranslation("second-factor.set-up-title")), instruction, setup,
                CodeFields.hiddenUsername(email), code,
                // UC-010 BR-002: "Later" is not offered to a User Account granted the Platform Host role
                secondFactorRequired ? Bok.actions(enable) : Bok.actions(enable, later));
    }

    private void enable() {
        try {
            secondFactorService.verify(secret, code.getValue());
        }
        catch (WrongVerificationCodeException ex) {
            // UC-046 A1: nothing kept, the same secret stays
            code.setInvalid(true);
            code.setErrorMessage(getTranslation("second-factor.wrong-code"));
            return;
        }
        complete();
    }

    // UC-010 steps 5 to 8; the confirmation of UC-046 step 5 is not shown (A2 step 4)
    private void complete() {
        CompletedWithPassword completed;
        try {
            completed = invitationService.completeWithPassword(new CompleteWithPassword(token, chosenPassword,
                    secret, device.deviceIdentifier().orElse(null), device.userAgent()));
        }
        catch (InvitationRefusedException ex) {
            // UC-010 A3: the password and the secret kept aside are discarded
            show(ex.refusal());
            return;
        }
        catch (SecondFactorRequiredException ex) {
            // UC-010 BR-002: granted the Platform Host role meanwhile; the choice starts again without "Later"
            show(invitationService.open(token));
            return;
        }
        chosenPassword = null;
        secret = null;
        if (completed.recoveryCodes().isEmpty()) {
            signIn(completed.signedIn());
            return;
        }
        // UC-010 step 8: first the Recovery Codes stored in step 5, as UC-046 BR-004 describes
        result.setText("");
        step.removeAll();
        step.add(RecoveryCodesPanel.create(completed.recoveryCodes(), () -> signIn(completed.signedIn())));
    }

    // UC-010 step 8
    private void signIn(SignInOutcome.SignedIn signedIn) {
        StaffUserSession.signIn(signedIn.staffUser());
        // UC-011 BR-006: the browser keeps its identifier for one year
        device.storeDeviceIdentifier(signedIn.deviceIdentifier());
        signInMarker.markSignedIn();
        if (signedIn.selectedActivity().isPresent()) {
            StaffUserSession.select(signedIn.selectedActivity().get());
        }
        else {
            // UC-011 A9 with several Activities to choose from, A6 without any
            StaffUserSession.askToChoose(signedIn.activitiesToChoose());
        }
        UI.getCurrent().navigate(DashboardView.class);
    }

    @Override
    public String getPageTitle() {
        return getTranslation("invitation.title");
    }
}
