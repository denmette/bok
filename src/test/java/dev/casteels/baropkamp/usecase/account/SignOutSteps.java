package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Paragraph;
import dev.casteels.baropkamp.account.ui.DashboardView;
import dev.casteels.baropkamp.account.ui.SignInView;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.core.env.Environment;

/**
 * Steps of UC-045 Sign Out, in the window of {@link SignInSteps}.
 */
public class SignOutSteps {

    private final SignInSteps signIn;
    private final Environment environment;

    public SignOutSteps(SignInSteps signIn, Environment environment) {
        this.signIn = signIn;
        this.environment = environment;
    }

    @When("the Staff User chooses {string} in the header")
    public void chooseInHeader(String choice) {
        BrowserlessUIContext window = signIn.window();
        Button button = window.find(Button.class).id("sign-out");
        assertThat(button.getText()).isEqualTo(choice);
        try {
            window.test(button).click();
        }
        catch (RuntimeException ex) {
            // Browserless's mock response cannot tell Spring Security's redirect after the sign-out whether it
            // is committed; the sign-out itself has run by then. Any other failure is a real one.
            if (!failsOnMockResponse(ex)) {
                throw ex;
            }
        }
        // the browser follows the address the sign-out sends it to (SecurityConfiguration)
        String location = window.getExternalNavigationURL();
        window.navigate(location != null ? location.replaceFirst("^/", "") : "sign-in?" + SignInView.SIGNED_OUT,
                SignInView.class);
    }

    private static boolean failsOnMockResponse(Throwable ex) {
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause instanceof UnsupportedOperationException && cause.getStackTrace().length > 0
                    && cause.getStackTrace()[0].getClassName().equals("com.vaadin.browserless.mocks.MockResponse")) {
                return true;
            }
        }
        return false;
    }

    @When("the Staff User does nothing in the operational application for 30 minutes")
    public void inactiveFor30Minutes() {
        signIn.endSession();
    }

    @When("the Staff User opens the operational application again in the same browser")
    public void openAgain() {
        signIn.openWindow().getUI().navigate("");
    }

    @Then("the screen offers {string}")
    public void screenOffers(String choice) {
        assertThat(signIn.window().find(Button.class).id("sign-out").getText()).isEqualTo(choice);
    }

    @Then("the sign-in is shown with the message {string}")
    public void signInWithMessage(String message) {
        BrowserlessUIContext window = signIn.window();
        assertThat(window.find(SignInView.class).exists()).as("sign-in").isTrue();
        assertThat(window.find(Paragraph.class).id("signed-out-message").getText()).isEqualTo(message);
    }

    @Then("no screen of the operational application opens in this browser any more")
    public void noScreenOpens() {
        BrowserlessUIContext window = signIn.window();
        window.getUI().navigate("");
        assertThat(window.find(DashboardView.class).exists()).isFalse();
        assertThat(window.find(SignInView.class).exists()).isTrue();
    }

    @Then("a session ends 30 minutes after the last action of the Staff User")
    public void sessionTimeout() {
        assertThat(environment.getProperty("server.servlet.session.timeout")).isEqualTo("30m");
    }

    @Then("what an open screen sends by itself does not keep the session open")
    public void heartbeatsDoNotCount() {
        assertThat(environment.getProperty("vaadin.closeIdleSessions", Boolean.class)).isTrue();
    }
}
