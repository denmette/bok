package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;

/**
 * The fields of a verification code and a Recovery Code, and the hidden username a password manager pairs a
 * password or code with, so that it does not fill the email address into the code field.
 */
final class CodeFields {

    private CodeFields() {
    }

    /** The field of the code of the Second Factor (UC-011 A2 step 3, UC-046 step 3). */
    static TextField verificationCode() {
        TextField code = new TextField();
        code.setLabel(code.getTranslation("sign-in.verification-code"));
        // Autocomplete has no constant for one-time codes; the text field passes the attribute to its input
        code.getElement().setAttribute("autocomplete", "one-time-code");
        code.getElement().setAttribute("name", "one-time-code");
        code.getElement().setAttribute("inputmode", "numeric");
        return code;
    }

    /** The field of a Recovery Code (UC-011 A14); no one-time code of an authenticator app is filled in. */
    static TextField recoveryCode() {
        TextField code = new TextField();
        code.setLabel(code.getTranslation("sign-in.recovery-code"));
        code.setAutocomplete(Autocomplete.OFF);
        code.getElement().setAttribute("name", "recovery-code");
        return code;
    }

    /** A field of the current password of the signed-in or signing-in Staff User. */
    static void currentPassword(PasswordField password) {
        password.setAutocomplete(Autocomplete.CURRENT_PASSWORD);
    }

    /**
     * A username field nobody sees, before a password or code of a form without a visible email address, as
     * browsers recommend for password managers.
     */
    static Input hiddenUsername(String email) {
        Input username = new Input();
        username.setType("text");
        username.setValue(email);
        username.getElement().setAttribute("autocomplete", "username");
        username.getElement().setAttribute("name", "username");
        username.getElement().setAttribute("hidden", true);
        username.getElement().setAttribute("tabindex", "-1");
        username.getElement().setAttribute("aria-hidden", "true");
        username.setId("hidden-username");
        return username;
    }
}
