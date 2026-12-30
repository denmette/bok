package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import dev.casteels.baropkamp.account.OwnUserAccount;
import dev.casteels.baropkamp.account.OwnUserAccountService;
import dev.casteels.baropkamp.account.PasskeyChallenge;
import dev.casteels.baropkamp.account.PasskeyNotConfirmedException;
import dev.casteels.baropkamp.account.PasswordSignInBlockedException;
import dev.casteels.baropkamp.account.RecentConfirmation;
import dev.casteels.baropkamp.account.SignedInStaffUser;
import dev.casteels.baropkamp.account.WrongPasswordException;
import dev.casteels.baropkamp.account.WrongVerificationCodeException;
import java.util.function.Consumer;

/**
 * UC-048 BR-002: the confirmation with a current sign-in method, the password with its code or a Passkey, before a
 * change when the sign-in is 10 minutes old or older. "Annuleren" changes nothing (A11).
 */
class ConfirmSignInDialog extends Dialog {

    private final OwnUserAccountService service;
    private final PasskeyDevice passkeyDevice;
    private final SignedInStaffUser staffUser;
    private final Consumer<RecentConfirmation> change;
    private final PasswordField password = new PasswordField();
    private final TextField code = new TextField();

    /**
     * @param passkeyOnly UC-048 A14 step 1: only a Passkey confirms
     * @param change what the confirmation is for
     */
    ConfirmSignInDialog(OwnUserAccountService service, PasskeyDevice passkeyDevice, SignedInStaffUser staffUser,
            OwnUserAccount account, boolean passkeyOnly, Consumer<RecentConfirmation> change) {
        this.service = service;
        this.passkeyDevice = passkeyDevice;
        this.staffUser = staffUser;
        this.change = change;
        setHeaderTitle(getTranslation("confirm-sign-in.title"));
        // the choices sit together in the footer, the primary one last
        getFooter().add(new Button(getTranslation("account.cancel"), click -> close()));
        VerticalLayout content = new VerticalLayout(new Paragraph(getTranslation("confirm-sign-in.instruction")));
        content.setPadding(false);
        Button confirm = new Button(getTranslation("confirm-sign-in.submit"), click -> confirmWithPassword());
        confirm.addThemeVariants(ButtonVariant.PRIMARY);
        if (account.hasPassword() && !passkeyOnly) {
            password.setLabel(getTranslation("sign-in.password"));
            password.setWidthFull();
            content.add(password);
            if (account.hasSecondFactor()) {
                code.setLabel(getTranslation("sign-in.verification-code"));
                code.setWidthFull();
                code.getElement().setAttribute("autocomplete", "one-time-code");
                code.getElement().setAttribute("inputmode", "numeric");
                content.add(code);
            }
        }
        if (!account.passkeys().isEmpty()) {
            getFooter().add(new Button(getTranslation("confirm-sign-in.passkey"), click -> confirmWithPasskey()));
        }
        if (account.hasPassword() && !passkeyOnly) {
            getFooter().add(confirm);
        }
        add(content);
        // UC-048 A11: without the confirmation nothing changes, through Annuleren
    }

    private void confirmWithPassword() {
        RecentConfirmation confirmation;
        try {
            confirmation = service.confirmWithPassword(staffUser, password.getValue(), code.getValue());
        }
        catch (WrongPasswordException ex) {
            password.setInvalid(true);
            password.setErrorMessage(getTranslation("account.wrong-password"));
            return;
        }
        catch (WrongVerificationCodeException ex) {
            password.setInvalid(false);
            code.setInvalid(true);
            code.setErrorMessage(getTranslation("second-factor.wrong-code"));
            return;
        }
        catch (PasswordSignInBlockedException ex) {
            // UC-048 A11: during a block nothing is checked, with the message of UC-011 A7
            code.setInvalid(false);
            password.setInvalid(true);
            password.setErrorMessage(getTranslation("sign-in.blocked"));
            return;
        }
        close();
        change.accept(confirmation);
    }

    private void confirmWithPasskey() {
        PasskeyChallenge challenge = service.startPasskeyConfirmation();
        passkeyDevice.confirm(challenge.optionsJson(), answer -> {
            RecentConfirmation confirmation = null;
            if (answer.isPresent()) {
                try {
                    confirmation = service.confirmWithPasskey(staffUser, challenge, answer.get());
                }
                catch (PasskeyNotConfirmedException ex) {
                    // UC-048 A11: not confirmed, as when the device gives no answer
                }
            }
            close();
            if (confirmation == null) {
                Notification.show(getTranslation("confirm-sign-in.not-confirmed"), 8000,
                        Notification.Position.TOP_CENTER).addThemeVariants(NotificationVariant.ERROR);
                return;
            }
            change.accept(confirmation);
        });
    }
}
