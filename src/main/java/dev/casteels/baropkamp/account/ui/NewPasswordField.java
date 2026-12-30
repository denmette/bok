package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.textfield.PasswordField;
import dev.casteels.baropkamp.account.NewPasswordRefusedException;

/**
 * UC-048 BR-004: a field for a new password, with the hint of the password rule, and its marking when the new
 * password is refused (UC-048 A2, A14, UC-010 A2 step 1).
 */
final class NewPasswordField {

    private NewPasswordField() {
    }

    /** A field for a new password with the label of the key. */
    static PasswordField create(String labelKey) {
        PasswordField field = new PasswordField();
        field.setLabel(field.getTranslation(labelKey));
        field.getElement().setAttribute("autocomplete", "new-password");
        // UC-048 BR-004: Every field for a new password shows the hint "Minstens 12 tekens.".
        field.setHelperText(field.getTranslation("password.hint"));
        return field;
    }

    /** Marks the field with the reason the new password is refused. */
    static void markRefused(PasswordField field, NewPasswordRefusedException refusal) {
        field.setInvalid(true);
        field.setErrorMessage(field.getTranslation(switch (refusal.reason()) {
            case ENTRIES_DIFFER -> "account.passwords-differ";
            // UC-048 BR-004: at least 12 characters
            case TOO_SHORT -> "invitation.password-too-short";
            // UC-048 BR-004: different from the current password
            case SAME_AS_CURRENT -> "account.password-same";
            // UC-048 BR-004: not known from a data leak
            case LEAKED -> "password.leaked";
        }));
    }
}
