package dev.casteels.baropkamp.usecase.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Paragraph;
import dev.casteels.baropkamp.account.ui.DashboardView;
import dev.casteels.baropkamp.account.ui.SignInView;
import dev.casteels.baropkamp.security.InactivitySignOutFilter;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

/**
 * Steps of UC-045 Sign Out, in the window of {@link SignInSteps}.
 */
public class SignOutSteps {

    private final SignInSteps signIn;
    private final InactivitySignOutFilter inactivitySignOut;
    private MockHttpSession session;
    private Instant lastAction;
    private Instant now;
    private boolean endedBeforeHandled;

    public SignOutSteps(SignInSteps signIn, FilterRegistrationBean<InactivitySignOutFilter> inactivitySignOut) {
        this.signIn = signIn;
        this.inactivitySignOut = inactivitySignOut.getFilter();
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
        signIn.openWindow().getUI().navigate("app");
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
        window.getUI().navigate("app");
        assertThat(window.find(DashboardView.class).exists()).isFalse();
        assertThat(window.find(SignInView.class).exists()).isTrue();
    }

    @Given("a Staff User's session in which the last action was just now")
    public void sessionWithAction() throws Exception {
        session = new MockHttpSession();
        now = Instant.parse("2027-07-10T10:00:00Z");
        request(false);
    }

    @When("the Staff User acts again {int} minutes and {int} seconds after the last action")
    public void actsAgain(int minutes, int seconds) throws Exception {
        now = lastAction.plus(Duration.ofMinutes(minutes).plusSeconds(seconds));
        request(false);
    }

    @When("the open screen sends by itself every {int} minutes for {int} minutes")
    public void heartbeats(int every, int during) throws Exception {
        Instant start = now;
        for (int minute = every; minute <= during; minute += every) {
            now = start.plus(Duration.ofMinutes(minute));
            request(true);
        }
    }

    @Then("the session is still open")
    public void stillOpen() {
        assertThat(session.isInvalid()).isFalse();
    }

    @Then("the session has ended before the action is handled")
    public void endedBeforeHandled() {
        assertThat(session.isInvalid()).isTrue();
        assertThat(endedBeforeHandled).isTrue();
    }

    /** One request of the browser at the moment {@code now}: an action, or what the open screen sends itself. */
    private void request(boolean heartbeat) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/");
        request.setSession(session);
        if (heartbeat) {
            request.setParameter("v-r", "heartbeat");
        }
        inactivitySignOut.withClock(Clock.fixed(now, ZoneOffset.UTC)).doFilter(request,
                new MockHttpServletResponse(), (handled, response) -> endedBeforeHandled = session.isInvalid());
        if (!heartbeat && !session.isInvalid()) {
            lastAction = now;
        }
    }
}
