package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import dev.casteels.baropkamp.Platform;
import dev.casteels.baropkamp.account.AccountPasskey;
import dev.casteels.baropkamp.account.EmailAddressAlreadyUsedException;
import dev.casteels.baropkamp.account.EmailChangeService;
import dev.casteels.baropkamp.account.LastSignInMethodException;
import dev.casteels.baropkamp.account.NewPasswordRefusedException;
import dev.casteels.baropkamp.account.OwnUserAccount;
import dev.casteels.baropkamp.account.OwnUserAccountService;
import dev.casteels.baropkamp.account.PasskeyNameRefusedException;
import dev.casteels.baropkamp.account.PasskeyNotConfirmedException;
import dev.casteels.baropkamp.account.PasskeyRegistration;
import dev.casteels.baropkamp.account.PasswordSignInBlockedException;
import dev.casteels.baropkamp.account.RecentConfirmation;
import dev.casteels.baropkamp.account.SecondFactor;
import dev.casteels.baropkamp.account.SecondFactorRequiredException;
import dev.casteels.baropkamp.account.SignedInStaffUser;
import dev.casteels.baropkamp.account.WrongPasswordException;
import dev.casteels.baropkamp.account.WrongVerificationCodeException;
import dev.casteels.baropkamp.ui.Bok;
import jakarta.annotation.security.PermitAll;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/**
 * UC-048 Manage Own User Account: the name, the email address and the sign-in methods of the signed-in Staff
 * User. The Identity Providers follow with UC-050 (A6, A7).
 */
@Route(value = "account", layout = MainLayout.class)
@PermitAll
public class ManageOwnUserAccountView extends VerticalLayout implements HasDynamicTitle, BeforeEnterObserver {

    private final OwnUserAccountService service;
    private final EmailChangeService emailChangeService;
    private final BrowserDevice device;
    private final PasskeyDevice passkeyDevice;

    private final Div content = new Div();
    private SignedInStaffUser staffUser;
    private OwnUserAccount account;

    public ManageOwnUserAccountView(OwnUserAccountService service, EmailChangeService emailChangeService,
            BrowserDevice device, PasskeyDevice passkeyDevice) {
        this.service = service;
        this.emailChangeService = emailChangeService;
        this.device = device;
        this.passkeyDevice = passkeyDevice;
        setPadding(false);
        setSpacing(false);
        addClassName("bok-page");
        Div head = new Div(new H1(getTranslation("account.title")));
        head.addClassName("bok-page-head");
        content.addClassName("bok-cards");
        add(head, content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        showAccount();
    }

    // UC-048 step 2: the name, the email address and the sign-in methods, each with the changes BR-001 allows
    private void showAccount() {
        staffUser = StaffUserSession.staffUser().orElseThrow();
        account = service.show(staffUser.userAccountId());
        content.removeAll();
        content.add(nameAndEmail(), signInMethods());
    }

    private Div nameAndEmail() {
        TextField name = new TextField(getTranslation("account.name"));
        name.setValue(account.name());
        Button saveName = new Button(getTranslation("account.save-name"), click -> changeName(name));
        EmailField email = new EmailField(getTranslation("account.email"));
        email.setValue(account.email());
        Paragraph emailResult = new Paragraph();
        emailResult.setId("account-email-result");
        Button changeEmail = new Button(getTranslation("account.change-email"),
                click -> changeEmail(email, emailResult));
        return Bok.card(fieldWithAction(name, saveName), fieldWithAction(email, changeEmail),
                Bok.alert(Bok.Alert.INFO, emailResult));
    }

    private static Div fieldWithAction(Component field, Button action) {
        Div row = new Div(field, action);
        row.addClassName("bok-field-action");
        return row;
    }

    // one sign-in method: its name, a detail under it, and its actions on the same row
    private static Div methodRow(Div row, Button... actions) {
        Div buttons = new Div(actions);
        buttons.addClassName("bok-method-actions");
        row.add(buttons);
        row.addClassName("bok-method");
        return row;
    }

    private Div signInMethods() {
        Div methods = Bok.card(new H2(getTranslation("account.sign-in-methods")));
        if (account.hasPassword()) {
            Div password = new Div(new Span(getTranslation("account.password")));
            password.setId("account-password");
            password.addClassName("bok-method-text");
            Button change = new Button(getTranslation("account.change-password"), click -> showChangePassword());
            if (account.hasSecondFactor()) {
                password.add(new Span(getTranslation("account.password-with-second-factor")));
                Button replace = new Button(getTranslation("account.replace-second-factor"),
                        click -> withRecentConfirmation(false, this::replaceSecondFactor));
                Button remove = new Button(getTranslation("account.remove-second-factor"),
                        click -> withConfirmation(false, this::removeSecondFactor));
                // UC-048 BR-001: The Second Factor of a Platform Host can be replaced but not removed.
                methods.add(account.secondFactorRemovable() ? methodRow(new Div(password), change, replace, remove)
                        : methodRow(new Div(password), change, replace));
                // UC-048 step 2: the number of unused Recovery Codes with the choice of A17
                Paragraph unused = new Paragraph(getTranslation("account.unused-recovery-codes",
                        account.unusedRecoveryCodes()));
                unused.setId("account-recovery-codes");
                methods.add(Bok.alert(Bok.Alert.INFO, unused, new Button(getTranslation("account.new-recovery-codes"),
                        click -> withRecentConfirmation(false, this::newRecoveryCodes))));
            }
            else {
                methods.add(methodRow(new Div(password), change));
                // UC-048 step 2: the message of UC-011 BR-009 with the choice "Nu instellen" (A15)
                Paragraph notEnabled = new Paragraph(getTranslation("second-factor.not-enabled"));
                notEnabled.setId("second-factor-not-enabled");
                methods.add(Bok.alert(Bok.Alert.WARNING, notEnabled, new Button(
                        getTranslation("second-factor.set-up-now"),
                        click -> withRecentConfirmation(false, this::setUpSecondFactor))));
            }
        }
        else {
            // UC-048 BR-001: a User Account without a password can set one (A14)
            Paragraph noPassword = new Paragraph(getTranslation("account.no-password"));
            noPassword.setId("account-no-password");
            methods.add(Bok.alert(Bok.Alert.INFO, noPassword, new Button(getTranslation("account.set-password"),
                    click -> withRecentConfirmation(true, this::showSetPassword))));
        }
        DateTimeFormatter date = DateTimeFormatter.ofPattern(getTranslation("account.date"), Platform.LOCALE);
        for (AccountPasskey passkey : account.passkeys()) {
            // UC-048 step 2: its name (BR-007), the date it was added and the date it was last used
            Div row = new Div(new Span(passkey.label() == null ? getTranslation("account.passkey") : passkey.label()),
                    new Span(getTranslation("account.passkey-added-on",
                            date.format(passkey.addedAt().atZoneSameInstant(Platform.ZONE)))),
                    new Span(passkey.lastUsedAt() == null ? getTranslation("account.passkey-not-used")
                            : getTranslation("account.passkey-last-used",
                                    date.format(passkey.lastUsedAt().atZoneSameInstant(Platform.ZONE)))));
            row.addClassName("bok-passkey");
            // UC-048 A18: renaming needs no recent confirmation (BR-002)
            Button rename = new Button(getTranslation("account.rename-passkey"), click -> showRenamePasskey(passkey));
            Button remove = new Button(getTranslation("account.remove-passkey"),
                    click -> withConfirmation(false, confirmation -> removePasskey(passkey, confirmation)));
            // UC-048 BR-001: A Passkey can be removed while the User Account keeps another sign-in method.
            methods.add(account.passkeyRemovable() ? methodRow(row, rename, remove) : methodRow(row, rename));
        }
        methods.add(Bok.actions(new Button(getTranslation("account.add-passkey"),
                click -> withRecentConfirmation(false, this::addPasskey))));
        if (account.lonePlatformHostAdvice()) {
            // UC-048 step 2: the only active Platform Host without a Passkey is advised (OQ-233)
            Paragraph advice = new Paragraph(getTranslation("account.lone-platform-host"));
            advice.setId("account-lone-platform-host");
            methods.add(Bok.alert(Bok.Alert.WARNING, advice));
        }
        return methods;
    }

    // UC-048 BR-002: the change goes ahead after a sign-in less than 10 minutes ago, or after the confirmation
    private void withRecentConfirmation(boolean passkeyOnly, Consumer<RecentConfirmation> change) {
        if (service.signedInRecently(staffUser)) {
            change.accept(null);
            return;
        }
        withConfirmation(passkeyOnly, change);
    }

    // UC-048 BR-002: a removal (A4, A8) always asks, however recently the Staff User signed in
    private void withConfirmation(boolean passkeyOnly, Consumer<RecentConfirmation> change) {
        new ConfirmSignInDialog(service, passkeyDevice, staffUser, account, passkeyOnly, change).open();
    }

    // UC-048 A9: checked as UC-009 A4, stored, and the account shown again
    private void changeName(TextField name) {
        String value = name.getValue().strip();
        // UC-009 A4: A missing name or one longer than 100 characters is refused.
        if (value.isEmpty() || value.length() > 100) {
            name.setInvalid(true);
            name.setErrorMessage(getTranslation(value.isEmpty() ? "account.name-missing" : "account.name-too-long"));
            return;
        }
        StaffUserSession.changed(service.changeName(staffUser, value));
        UI.getCurrent().refreshCurrentRoute(false);
    }

    // UC-048 A10 steps 1-3, A16
    private void changeEmail(EmailField email, Paragraph result) {
        String value = email.getValue() == null ? "" : email.getValue().strip();
        // UC-009 A2: A missing, invalid or too long email address is refused.
        String invalid = value.isEmpty() ? "create-user-account.email-missing"
                : new EmailValidator("").apply(value, null).isError() ? "create-user-account.email-invalid"
                : value.length() > 254 ? "create-user-account.email-too-long" : null;
        if (invalid != null) {
            email.setInvalid(true);
            email.setErrorMessage(getTranslation(invalid));
            return;
        }
        withRecentConfirmation(false, confirmation -> {
            boolean sent;
            try {
                sent = emailChangeService.requestChange(staffUser, confirmation, value, device.userAgent());
            }
            catch (EmailAddressAlreadyUsedException ex) {
                // UC-048 A10 step 2: an address another User Account uses changes nothing
                email.setInvalid(true);
                email.setErrorMessage(getTranslation("create-user-account.email-used-field"));
                return;
            }
            email.setInvalid(false);
            result.setText(getTranslation(sent ? "account.email-sent" : "account.email-not-sent", value));
        });
    }

    // UC-048 step 3: the current password, the code when a Second Factor is set up, and the new password twice
    private void showChangePassword() {
        PasswordField current = new PasswordField(getTranslation("account.current-password"));
        CodeFields.currentPassword(current);
        TextField code = CodeFields.verificationCode();
        PasswordField newPassword = NewPasswordField.create("account.new-password");
        PasswordField repeated = NewPasswordField.create("account.repeat-password");
        Button save = new Button(getTranslation("account.save-password"), click -> {
            current.setInvalid(false);
            code.setInvalid(false);
            newPassword.setInvalid(false);
            try {
                service.changePassword(staffUser, current.getValue(), code.getValue(), newPassword.getValue(),
                        repeated.getValue(), device.userAgent());
            }
            catch (WrongPasswordException ex) {
                // UC-048 A1: nothing changes, and the wrong field is marked
                mark(current, "account.wrong-password");
                return;
            }
            catch (WrongVerificationCodeException ex) {
                mark(code, "second-factor.wrong-code");
                return;
            }
            catch (PasswordSignInBlockedException ex) {
                // UC-048 A1: during a block nothing is checked, with the message of UC-011 A7
                mark(current, "sign-in.blocked");
                return;
            }
            catch (NewPasswordRefusedException ex) {
                // UC-048 A2: nothing changes, and the new password is marked with the reason
                NewPasswordField.markRefused(newPassword, ex);
                return;
            }
            confirmed("account.password-changed");
        });
        save.addThemeVariants(ButtonVariant.PRIMARY);
        Div form = Bok.card(new H2(getTranslation("account.change-password")),
                CodeFields.hiddenUsername(account.email()), current);
        if (account.hasSecondFactor()) {
            form.add(code);
        }
        form.add(newPassword, repeated, Bok.actions(save, cancel()));
        content.removeAll();
        content.add(form);
    }

    // UC-048 A14 steps 2-4
    private void showSetPassword(RecentConfirmation confirmation) {
        PasswordField newPassword = NewPasswordField.create("account.new-password");
        PasswordField repeated = NewPasswordField.create("account.repeat-password");
        Button save = new Button(getTranslation("account.save-password"), click -> {
            try {
                service.setPassword(staffUser, confirmation, newPassword.getValue(), repeated.getValue(),
                        device.userAgent());
            }
            catch (NewPasswordRefusedException ex) {
                // UC-048 A14 step 3: nothing changes, and the new password is marked with the reason
                NewPasswordField.markRefused(newPassword, ex);
                return;
            }
            confirmed("account.password-set");
        });
        save.addThemeVariants(ButtonVariant.PRIMARY);
        content.removeAll();
        content.add(Bok.card(new H2(getTranslation("account.set-password")), newPassword, repeated,
                Bok.actions(save, cancel())));
    }

    // UC-048 A15: the setup of UC-046 steps 1 to 4 and A1, with "Later"
    private void setUpSecondFactor(RecentConfirmation confirmation) {
        showSecondFactorSetUp(confirmation, "second-factor.later", (secret, code) -> {
            List<String> codes = service.setUpSecondFactor(staffUser, confirmation, secret, code,
                    device.userAgent());
            // UC-048 A15 step 3: the confirmation of UC-046 step 5 with the Recovery Codes, then the account
            Notification.show(getTranslation("second-factor.enabled")).addThemeVariants(NotificationVariant.SUCCESS);
            showRecoveryCodes(codes, this::showAccount);
        });
    }

    // UC-048 A3: the setup of UC-046 steps 1 to 4 and A1, with "Annuleren" in place of "Later"
    private void replaceSecondFactor(RecentConfirmation confirmation) {
        showSecondFactorSetUp(confirmation, "account.cancel", (secret, code) -> {
            List<String> codes = service.replaceSecondFactor(staffUser, confirmation, secret, code,
                    device.userAgent());
            // UC-048 A3 step 3: the new Recovery Codes, then the account again with a confirmation
            showRecoveryCodes(codes, () -> confirmed("account.second-factor-replaced"));
        });
    }

    // UC-048 A17: a new set of Recovery Codes, shown once, then the account with the number of unused codes
    private void newRecoveryCodes(RecentConfirmation confirmation) {
        showRecoveryCodes(service.newRecoveryCodes(staffUser, confirmation, device.userAgent()), this::showAccount);
    }

    // UC-046 BR-004: shown once, until "Ik heb mijn herstelcodes bewaard"
    private void showRecoveryCodes(List<String> codes, Runnable saved) {
        content.removeAll();
        content.add(Bok.card(RecoveryCodesPanel.create(codes, saved)));
    }

    private interface SecondFactorChange {
        void store(String secret, String code);
    }

    private void showSecondFactorSetUp(RecentConfirmation confirmation, String leaveKey, SecondFactorChange change) {
        String secret = service.newSecondFactorSecret(staffUser, confirmation);
        Image qrCode = new Image(SetUpSecondFactorView.qrCode(SecondFactor.keyUri(secret, account.email())),
                getTranslation("second-factor.qr-code"));
        qrCode.setId("second-factor-qr-code");
        Span secretText = new Span(secret.replaceAll("(.{4})(?!$)", "$1 "));
        secretText.setId("second-factor-secret");
        secretText.addClassName("bok-secret");
        Paragraph help = new Paragraph(getTranslation("second-factor.help"));
        help.addClassName("bok-help");
        TextField code = CodeFields.verificationCode();
        code.setWidth("16em");
        Button enable = new Button(getTranslation("second-factor.enable"), click -> {
            try {
                change.store(secret, code.getValue());
            }
            catch (WrongVerificationCodeException ex) {
                // UC-046 A1: nothing stored, the same secret stays
                mark(code, "second-factor.wrong-code");
            }
        });
        enable.addThemeVariants(ButtonVariant.PRIMARY);
        // UC-046 A2, UC-048 A3: nothing stored, no event, no notification; the account is shown again
        Button leave = new Button(getTranslation(leaveKey), click -> showAccount());
        Div secretColumn = new Div(secretText, help);
        secretColumn.addClassName("bok-setup-secret");
        Div setup = new Div(qrCode, secretColumn);
        setup.addClassName("bok-setup");
        Div actions = Bok.actions(enable, leave);
        actions.addClassName("bok-start");
        content.removeAll();
        content.add(Bok.card(new H2(getTranslation("second-factor.set-up-title")),
                new Paragraph(getTranslation("second-factor.instruction")), setup,
                CodeFields.hiddenUsername(account.email()), code, actions));
    }

    // UC-048 A4
    private void removeSecondFactor(RecentConfirmation confirmation) {
        try {
            service.removeSecondFactor(staffUser, confirmation, device.userAgent());
        }
        catch (SecondFactorRequiredException ex) {
            // UC-048 A4 step 1: refused for a User Account with the Platform Host role (BR-001)
            refused("account.platform-host-second-factor");
            return;
        }
        confirmed("account.second-factor-removed");
    }

    // UC-048 A5, A13
    private void addPasskey(RecentConfirmation confirmation) {
        PasskeyRegistration registration = service.startPasskey(staffUser, confirmation, device.userAgent());
        passkeyDevice.register(registration.optionsJson(), answer -> {
            if (answer.isEmpty()) {
                // UC-048 A13: the device did not create the Passkey; nothing is stored
                refused("account.passkey-not-added");
                return;
            }
            showPasskeyName(registration.suggestedName(), "account.save-passkey", name -> {
                try {
                    service.addPasskey(staffUser, confirmation, registration, answer.get(), name,
                            device.userAgent());
                }
                catch (PasskeyNotConfirmedException ex) {
                    refused("account.passkey-not-added");
                    return;
                }
                confirmed("account.passkey-added");
            });
        });
    }

    // UC-048 A18
    private void showRenamePasskey(AccountPasskey passkey) {
        showPasskeyName(passkey.label() == null ? "" : passkey.label(), "account.save-name", name -> {
            service.renamePasskey(staffUser, passkey.credentialId(), name);
            showAccount();
        });
    }

    // UC-048 A5 step 1, A18 step 1: the name of the Passkey, suggested or current, which the Staff User changes
    private void showPasskeyName(String suggested, String saveKey, Consumer<String> store) {
        TextField name = new TextField(getTranslation("account.passkey-name"));
        name.setValue(suggested);
        name.setId("passkey-name");
        Button save = new Button(getTranslation(saveKey), click -> {
            try {
                store.accept(name.getValue());
            }
            catch (PasskeyNameRefusedException ex) {
                // UC-048 BR-007: an invalid name is marked with its message, and nothing is stored
                markPasskeyName(name, ex);
            }
        });
        save.addThemeVariants(ButtonVariant.PRIMARY);
        content.removeAll();
        content.add(Bok.card(new H2(getTranslation("account.passkey-name")), name, Bok.actions(save, cancel())));
        name.focus();
    }

    // UC-048 BR-007: "Geef de passkey een naam" for an empty name, "De naam is maximaal 50 tekens" for a long one
    static void markPasskeyName(TextField name, PasskeyNameRefusedException refusal) {
        name.setInvalid(true);
        name.setErrorMessage(name.getTranslation(refusal.empty() ? "account.passkey-name-missing"
                : "account.passkey-name-too-long"));
    }

    // UC-048 A8
    private void removePasskey(AccountPasskey passkey, RecentConfirmation confirmation) {
        try {
            service.removePasskey(staffUser, confirmation, passkey.credentialId(), device.userAgent());
        }
        catch (LastSignInMethodException ex) {
            // UC-048 A8 step 1: the last sign-in method stays (BR-001)
            refused("account.last-sign-in-method");
            return;
        }
        confirmed("account.passkey-removed");
    }

    private Button cancel() {
        return new Button(getTranslation("account.cancel"), click -> showAccount());
    }

    private void mark(com.vaadin.flow.component.HasValidation field, String key) {
        field.setInvalid(true);
        field.setErrorMessage(getTranslation(key));
    }

    // UC-048 step 5, C-012: the account is shown again with a confirmation
    private void confirmed(String key) {
        Notification.show(getTranslation(key)).addThemeVariants(NotificationVariant.SUCCESS);
        showAccount();
    }

    private void refused(String key) {
        Notification.show(getTranslation(key)).addThemeVariants(NotificationVariant.ERROR);
        showAccount();
    }

    @Override
    public String getPageTitle() {
        return getTranslation("account.title");
    }
}
