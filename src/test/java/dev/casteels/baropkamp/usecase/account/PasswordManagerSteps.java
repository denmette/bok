package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.dom.Element;
import io.cucumber.java.en.Then;

/**
 * Steps that check what a password manager reads from a form with a password, a verification code or a Recovery
 * Code: a hidden username, so that it fills no email address into a code (UC-011, UC-046, UC-048 BR-002).
 */
public class PasswordManagerSteps {

    private final SignInSteps signIn;

    public PasswordManagerSteps(SignInSteps signIn) {
        this.signIn = signIn;
    }

    @Then("a password manager is offered the verification code as a one-time code, with {string} as the hidden username")
    public void verificationCode(String email) {
        Element code = field("Verificatiecode").getElement();
        assertThat(code.getAttribute("autocomplete")).isEqualTo("one-time-code");
        assertThat(code.getAttribute("name")).isEqualTo("one-time-code");
        hiddenUsername(email);
    }

    @Then("a password manager is offered the Recovery Code as no one-time code, with {string} as the hidden username")
    public void recoveryCode(String email) {
        assertThat(field("Herstelcode").getElement().getAttribute("autocomplete")).isEqualTo("off");
        hiddenUsername(email);
    }

    @Then("a password manager is offered the current password, with {string} as the hidden username")
    public void currentPassword(String email) {
        BrowserlessUIContext window = signIn.window();
        PasswordField password = window.find(PasswordField.class).all().stream()
                .filter(each -> each.getElement().getAttribute("autocomplete") != null
                        && !"new-password".equals(each.getElement().getAttribute("autocomplete")))
                .findFirst().orElseThrow();
        assertThat(password.getElement().getAttribute("autocomplete")).isEqualTo("current-password");
        hiddenUsername(email);
    }

    private TextField field(String label) {
        return signIn.window().find(TextField.class).withCaption(label).all().stream().findFirst()
                .orElseThrow(() -> new AssertionError("No field " + label));
    }

    // what browsers recommend for a form without a visible username: a hidden one before the password or code
    private void hiddenUsername(String email) {
        Input username = signIn.window().find(Input.class).withId("hidden-username").all().stream().findFirst()
                .orElseThrow(() -> new AssertionError("No hidden username"));
        assertThat(username.getValue()).isEqualTo(email);
        assertThat(username.getElement().getAttribute("autocomplete")).isEqualTo("username");
        assertThat(username.getElement().hasAttribute("hidden")).isTrue();
        assertThat(username.getElement().getAttribute("aria-hidden")).isEqualTo("true");
    }
}
