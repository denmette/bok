package dev.casteels.baropkamp.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import com.deque.html.axecore.playwright.AxeBuilder;
import com.deque.html.axecore.results.Rule;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.ReducedMotion;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.RouteConfiguration;
import com.vaadin.flow.router.RouteData;
import com.vaadin.flow.server.VaadinServletContext;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.server.startup.ApplicationRouteRegistry;
import dev.casteels.baropkamp.TestcontainersConfiguration;
import dev.casteels.baropkamp.account.ui.CompleteUserAccountView;
import dev.casteels.baropkamp.usecase.account.SignInSteps;
import jakarta.annotation.security.RolesAllowed;
import jakarta.servlet.ServletContext;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * ADR-006, NFR-008: every registered route opened in a headless Chromium and checked with axe-core against the
 * WCAG 2.0 and 2.1 A and AA rules; a violation of impact serious or critical fails the test of that route. Each
 * test is named after the use case in the view's class Javadoc, NFR-008 and the route.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class AccessibilityIT {

    private static final List<String> WCAG_TAGS = List.of("wcag2a", "wcag2aa", "wcag21a", "wcag21aa");
    private static final List<String> FAILING_IMPACTS = List.of("serious", "critical");

    // test values of src/test/resources/db/migration/R__uc011_sign_in.sql and R__uc010_complete_user_account.sql
    private static final String TEST_PASSWORD = "Kampvuur-2027!";
    private static final String SECOND_FACTOR_SECRET = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ";
    // Paula Host: a Platform Host with a password and a Second Factor
    private static final String PLATFORM_HOST = "paula.host@example.test";
    // Wim Wachtwoord: a Member of one Activity with a password and no Second Factor, so its setup renders too
    private static final String STAFF_USER = "wim.wachtwoord@example.test";
    // a valid Invitation; every other route parameter is a link that no longer holds, which shows its message
    private static final Map<Class<?>, String> PARAMETERS = Map.of(CompleteUserAccountView.class, "uc010-ivo");
    private static final String UNKNOWN_LINK = "e2e-unknown-link";

    // the Email Service: replaced so that the sign-ins reach no mail server
    @MockitoBean
    private JavaMailSenderImpl mailSender;

    @LocalServerPort
    private int port;

    @Autowired
    private ServletContext servletContext;

    private static Playwright playwright;
    private static Browser browser;

    @BeforeAll
    static void startBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
    }

    @AfterAll
    static void stopBrowser() {
        playwright.close();
    }

    @TestFactory
    Stream<DynamicTest> everyView() {
        List<RouteData> routes = RouteConfiguration
                .forRegistry(ApplicationRouteRegistry.getInstance(new VaadinServletContext(servletContext)))
                .getAvailableRoutes();
        Page visitor = newPage();
        Page platformHost = signedIn(PLATFORM_HOST, true);
        Page staffUser = signedIn(STAFF_USER, false);
        Stream<DynamicTest> views = routes.stream().map(route -> {
            Class<? extends Component> view = route.getNavigationTarget();
            String path = "/" + path(route);
            Page page = view.isAnnotationPresent(AnonymousAllowed.class) ? visitor
                    : view.isAnnotationPresent(RolesAllowed.class) ? platformHost : staffUser;
            return DynamicTest.dynamicTest(useCase(view) + " NFR-008 " + path, () -> {
                open(page, path);
                assertEquals(path, URI.create(page.url()).getPath(), "the view was not shown: forwarded");
                check(page, path);
            });
        });
        Stream<DynamicTest> overlays = Stream.of(
                DynamicTest.dynamicTest("UC-011 NFR-008 /sign-in toast", () -> {
                    Page page = newPage();
                    open(page, "/sign-in");
                    // UC-011 BR-005: a failed sign-in shows Toast.error
                    page.locator("vaadin-email-field input").fill("e2e.nobody@example.test");
                    page.keyboard().press("Enter");
                    page.locator("vaadin-password-field input").fill("not-the-password");
                    page.keyboard().press("Enter");
                    page.locator("vaadin-notification-card").waitFor();
                    check(page, "/sign-in with toast");
                    page.context().close();
                }),
                DynamicTest.dynamicTest("UC-051 NFR-008 /second-factor-reset dialog", () -> {
                    open(platformHost, "/second-factor-reset");
                    platformHost.locator("#reset-second-factor-search input").fill("sam.staff@example.test");
                    platformHost.locator("vaadin-grid-cell-content", new Page.LocatorOptions()
                            .setHasText("Sam Staff")).first().click();
                    platformHost.locator("#reset-second-factor").click();
                    platformHost.locator("vaadin-confirm-dialog-overlay").waitFor();
                    check(platformHost, "/second-factor-reset with confirm dialog");
                    platformHost.keyboard().press("Escape");
                }));
        return Stream.concat(views, overlays).onClose(() -> {
            visitor.context().close();
            platformHost.context().close();
            staffUser.context().close();
        });
    }

    // UC-011 step 2 and A2: the email address, the password and, when there is one, the Second Factor's code
    private Page signedIn(String email, boolean secondFactor) {
        Page page = newPage();
        open(page, "/sign-in");
        page.locator("vaadin-email-field input").fill(email);
        page.keyboard().press("Enter");
        page.locator("vaadin-password-field input").fill(TEST_PASSWORD);
        page.keyboard().press("Enter");
        if (secondFactor) {
            page.locator("vaadin-text-field input").fill(SignInSteps.code(SECOND_FACTOR_SECRET, 0));
            page.keyboard().press("Enter");
        }
        page.waitForURL(url -> !URI.create(url).getPath().equals("/sign-in"));
        return page;
    }

    // the scroll-driven reveal of the public website fades out what is not scrolled into view; with reduced
    // motion, which the styles honour, every text shows in the colours a reader sees it in
    private static Page newPage() {
        return browser.newContext(new Browser.NewContextOptions().setReducedMotion(ReducedMotion.REDUCE)).newPage();
    }

    private void open(Page page, String path) {
        page.navigate("http://localhost:" + port + path);
        waitUntilIdle(page);
    }

    private static void waitUntilIdle(Page page) {
        page.waitForFunction("() => window.Vaadin && window.Vaadin.Flow && window.Vaadin.Flow.clients"
                + " && Object.values(window.Vaadin.Flow.clients).every(client => !client.isActive())"
                + " && document.fonts.status === 'loaded'");
    }

    private static void check(Page page, String what) {
        waitUntilIdle(page);
        // ADR-006: Vaadin's development tooling is not part of the application
        List<Rule> violations = new AxeBuilder(page).withTags(WCAG_TAGS).exclude("copilot-main")
                .exclude("vaadin-dev-tools").analyze().getViolations();
        violations.forEach(rule -> System.out.println("axe " + what + ": " + describe(rule)));
        List<Rule> failing = violations.stream().filter(rule -> FAILING_IMPACTS.contains(rule.getImpact()))
                .toList();
        if (!failing.isEmpty()) {
            fail(what + ": " + failing.stream().map(AccessibilityIT::describe)
                    .collect(Collectors.joining("\n", "\n", "")));
        }
    }

    private static String describe(Rule rule) {
        return rule.getImpact() + " " + rule.getId() + " (" + rule.getHelp() + ", " + rule.getHelpUrl() + ") on "
                + rule.getNodes().stream().map(node -> node.getTarget() + ": "
                                + node.getFailureSummary().replaceAll("\\s+", " "))
                        .collect(Collectors.joining("; "));
    }

    // a route parameter becomes a known value; an optional one is left out
    private static String path(RouteData route) {
        String value = PARAMETERS.getOrDefault(route.getNavigationTarget(), UNKNOWN_LINK);
        return route.getTemplate().replaceAll("/?:[^/]+\\?", "").replaceAll(":[^/]+", value);
    }

    private static final Pattern USE_CASE = Pattern.compile("/\\*\\*\\s*\\*\\s*(UC-\\d{3})");

    // the vaadin-flow-ui marker: the use case id opens the view's class Javadoc
    private static String useCase(Class<?> view) {
        Path source = Path.of("src/main/java", view.getName().replace('.', '/') + ".java");
        try {
            Matcher matcher = USE_CASE.matcher(Files.readString(source));
            return matcher.find() ? matcher.group(1) : "UC-???";
        }
        catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
