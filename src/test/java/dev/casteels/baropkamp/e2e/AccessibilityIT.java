package dev.casteels.baropkamp.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import com.deque.html.axecore.playwright.AxeBuilder;
import com.deque.html.axecore.results.Rule;
import com.google.gson.JsonObject;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.CDPSession;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.ReducedMotion;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.RouteConfiguration;
import com.vaadin.flow.router.RouteData;
import com.vaadin.flow.server.VaadinServletContext;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.server.startup.ApplicationRouteRegistry;
import dev.casteels.baropkamp.TestcontainersConfiguration;
import dev.casteels.baropkamp.account.LeakedPasswordServiceClient;
import dev.casteels.baropkamp.account.LeakedPasswordServiceClientFake;
import dev.casteels.baropkamp.account.ui.CompleteUserAccountView;
import dev.casteels.baropkamp.usecase.account.SignInSteps;
import jakarta.annotation.security.RolesAllowed;
import jakarta.servlet.ServletContext;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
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
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.mockito.Mockito;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * ADR-006, NFR-008: every registered route opened in a headless Chromium and checked with axe-core against the
 * WCAG 2.0 and 2.1 A and AA rules, and then every state a Tested use case shows in a view (each step, dialog, form
 * with its errors and toast, OQ-238); a violation of impact serious or critical fails the test of that route or
 * state. Each test is named after the use case in the view's class Javadoc, NFR-008, the route and the state.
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
    // Sara Instellingen: Primary Supervisor of "Bosklassen 2027" in Preparation, with a Second Factor
    // (src/test/resources/db/migration/R__uc005_configure_activity_settings.sql)
    private static final String SUPERVISOR = "sara.instellingen@example.test";
    // Wim Wachtwoord: a Member of one Activity with a password and no Second Factor, so its setup renders too
    private static final String STAFF_USER = "wim.wachtwoord@example.test";
    // a valid Invitation; every other route parameter is a link that no longer holds, which shows its message
    private static final Map<Class<?>, String> PARAMETERS = Map.of(CompleteUserAccountView.class, "uc010-ivo");
    private static final String UNKNOWN_LINK = "e2e-unknown-link";

    // the Email Service: replaced so that the sign-ins reach no mail server
    @MockitoBean
    private JavaMailSenderImpl mailSender;

    // the Leaked Password Service: replaced so that the new passwords reach no outside service (NFR-026)
    @TestBean
    private LeakedPasswordServiceClient leakedPasswordService;

    static LeakedPasswordServiceClient leakedPasswordService() {
        return new LeakedPasswordServiceClientFake();
    }

    @LocalServerPort
    private int port;

    @Autowired
    private ServletContext servletContext;

    @Autowired
    private JdbcClient jdbcClient;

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
        Page supervisor = signedIn(SUPERVISOR);
        Stream<DynamicTest> views = routes.stream().map(route -> {
            Class<? extends Component> view = route.getNavigationTarget();
            String path = "/" + path(route);
            Page page = view.isAnnotationPresent(AnonymousAllowed.class) ? visitor
                    : view.isAnnotationPresent(RolesAllowed.class)
                            ? (List.of(view.getAnnotation(RolesAllowed.class).value()).contains("SUPERVISOR")
                                    ? supervisor : platformHost)
                            : staffUser;
            return DynamicTest.dynamicTest(useCase(view) + " NFR-008 " + path, () -> {
                open(page, path);
                assertEquals(path, URI.create(page.url()).getPath(), "the view was not shown: forwarded");
                check(page, path);
            });
        });
        Stream<DynamicTest> states = states(visitor, platformHost, staffUser, supervisor);
        return Stream.concat(views, states).onClose(() -> PAGES.forEach(page -> page.context().close()));
    }

    // NFR-008 (OQ-238): every state a Tested use case shows in a view after it opens, in the order of its flows
    private Stream<DynamicTest> states(Page visitor, Page platformHost, Page staffUser, Page supervisor) {
        return Stream.of(
                state("UC-001 NFR-008 /aanvragen form with errors", () -> requestFormWithErrors(visitor, "/aanvragen")),
                state("UC-001 NFR-008 /aanvragen success toast", () -> requestSubmitted(visitor, "/aanvragen",
                        "toon.publiek@example.test", "Bedankt.")),
                state("UC-001 NFR-008 /aanvragen refusal toast", () -> withEmailRefused(() -> requestSubmitted(
                        visitor, "/aanvragen", "toon.geweigerd@example.test", "De bevestigingsmail"))),
                state("UC-001 NFR-008 /activity-registration-requests/new form with errors",
                        () -> requestFormWithErrors(staffUser, "/activity-registration-requests/new")),
                state("UC-001 NFR-008 /activity-registration-requests/new success toast",
                        () -> requestSubmitted(staffUser, "/activity-registration-requests/new", null,
                                "Je aanvraag is ingediend.")),
                state("UC-002 NFR-008 /activity-registration-requests details", () -> requestDetails(platformHost)),
                state("UC-002 NFR-008 /activity-registration-requests explanation missing", () -> {
                    requestDetails(platformHost);
                    button(platformHost, "Goedkeuren").click();
                    platformHost.getByText("Geef een toelichting").first().waitFor();
                    return platformHost;
                }),
                state("UC-002 NFR-008 /activity-registration-requests approved with warning toast",
                        () -> withEmailRefused(() -> requestApproved(platformHost))),
                state("UC-002 NFR-008 /activity-registration-requests no pending request",
                        () -> noPendingRequest(platformHost)),
                state("UC-003 NFR-008 /activities/new form with errors", () -> {
                    open(platformHost, "/activities/new");
                    button(platformHost, "Activiteit aanmaken").click();
                    platformHost.getByText("Vul dit veld in").first().waitFor();
                    return platformHost;
                }),
                state("UC-003 NFR-008 /activities/new success toast", () -> activityCreated(platformHost)),
                state("UC-004 NFR-008 /activities/primary-supervisor activity list", () -> activityList(platformHost)),
                state("UC-004 NFR-008 /activities/primary-supervisor current Primary Supervisor",
                        () -> activityWithPrimarySupervisor(platformHost)),
                state("UC-004 NFR-008 /activities/primary-supervisor remaining access not chosen", () -> {
                    activityWithPrimarySupervisor(platformHost);
                    button(platformHost, "Volgende").click();
                    platformHost.getByText("Kies wat de huidige hoofdleiding blijft").first().waitFor();
                    return platformHost;
                }),
                state("UC-004 NFR-008 /activities/primary-supervisor person with errors", () -> {
                    personStep(platformHost);
                    button(platformHost, "Volgende").click();
                    platformHost.getByText("Geef de naam van de persoon in").first().waitFor();
                    return platformHost;
                }),
                state("UC-004 NFR-008 /activities/primary-supervisor search results", () -> searchedPerson(platformHost)),
                state("UC-004 NFR-008 /activities/primary-supervisor summary", () -> summary(platformHost)),
                state("UC-004 NFR-008 /activities/primary-supervisor success toast", () -> {
                    summary(platformHost);
                    button(platformHost, "Aanstellen").click();
                    toast(platformHost, "is nu hoofdleiding van");
                    return platformHost;
                }),
                state("UC-005 NFR-008 /activity/settings time zone list", () -> {
                    open(supervisor, "/activity/settings");
                    supervisor.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Tijdzone")).press("ArrowDown");
                    supervisor.locator("vaadin-combo-box-item").first().waitFor();
                    return supervisor;
                }),
                state("UC-005 NFR-008 /activity/settings invalid duration and time zone", () -> {
                    open(supervisor, "/activity/settings");
                    field(supervisor, "Duur van een barsessie (minuten)").fill("0");
                    supervisor.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Tijdzone")).fill("Europe/Gent");
                    supervisor.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Tijdzone")).press("Enter");
                    button(supervisor, "Opslaan").click();
                    supervisor.getByText("Geef een geheel aantal minuten groter dan 0 in.").first().waitFor();
                    supervisor.getByText("Geef een geldige tijdzone in, zoals Europe/Brussels.").first().waitFor();
                    return supervisor;
                }),
                state("UC-005 NFR-008 /activity/settings success toast", () -> {
                    open(supervisor, "/activity/settings");
                    field(supervisor, "Duur van een barsessie (minuten)").fill("100");
                    button(supervisor, "Opslaan").click();
                    return toast(supervisor, "De instellingen zijn opgeslagen.");
                }),
                state("UC-005 NFR-008 /activity/settings ended meanwhile, refusal toast", () -> {
                    open(supervisor, "/activity/settings");
                    jdbcClient.sql("update activity set status = 'Completed' where id = 905201").update();
                    try {
                        button(supervisor, "Opslaan").click();
                        return toast(supervisor, "De activiteit is afgelopen");
                    }
                    finally {
                        jdbcClient.sql("update activity set status = 'Preparation' where id = 905201").update();
                    }
                }),
                state("UC-005 NFR-008 /activity/settings time zone changed after Preparation, refusal toast", () -> {
                    open(supervisor, "/activity/settings");
                    Locator timeZone = supervisor.getByRole(AriaRole.COMBOBOX,
                            new Page.GetByRoleOptions().setName("Tijdzone"));
                    timeZone.fill("Europe/Amsterdam");
                    timeZone.press("Enter");
                    jdbcClient.sql("update activity set status = 'Active' where id = 905201").update();
                    try {
                        button(supervisor, "Opslaan").click();
                        return toast(supervisor, "De tijdzone kan alleen gewijzigd worden tijdens de voorbereiding.");
                    }
                    finally {
                        jdbcClient.sql("update activity set status = 'Preparation' where id = 905201").update();
                    }
                }),
                state("UC-005 NFR-008 /activity/settings another Activity selected, refusal toast", () -> {
                    open(supervisor, "/activity/settings");
                    // UC-005 A6: a second tab of the same session selects another Activity
                    Page second = supervisor.context().newPage();
                    open(second, "/app");
                    switchActivity(second, "Sneeuwkamp 2027 (Assistent)");
                    button(supervisor, "Opslaan").click();
                    toast(supervisor, "Er is intussen een andere activiteit gekozen");
                    switchActivity(second, "Bosklassen 2027 (Hoofdleiding)");
                    second.close();
                    return supervisor;
                }),
                state("UC-005 NFR-008 /activity/settings Active, time zone locked", () -> {
                    Page page = signedIn("ada.assistent@example.test");
                    open(page, "/activity/settings");
                    page.getByText("De tijdzone kan alleen gewijzigd worden tijdens de voorbereiding.").first().waitFor();
                    return page;
                }),
                state("UC-005 NFR-008 /activity/settings Completed, read-only", () -> {
                    Page page = signedIn("cor.compleet@example.test");
                    open(page, "/activity/settings");
                    page.getByText("De activiteit is afgelopen; de instellingen kunnen niet meer gewijzigd worden.")
                            .first().waitFor();
                    return page;
                }),
                state("UC-009 NFR-008 /user-accounts/new form with errors", () -> {
                    open(platformHost, "/user-accounts/new");
                    button(platformHost, "Account aanmaken").click();
                    platformHost.getByText("Geef de naam van de persoon in").first().waitFor();
                    return platformHost;
                }),
                state("UC-009 NFR-008 /user-accounts/new success toast",
                        () -> userAccountCreated(platformHost, "Tessa Toegang", "tessa.toegang@example.test",
                                "Account aangemaakt")),
                state("UC-009 NFR-008 /user-accounts/new warning toast", () -> withEmailRefused(
                        () -> userAccountCreated(platformHost, "Tim Toegang", "tim.toegang@example.test",
                                "kon niet verstuurd worden"))),
                state("UC-009 NFR-008 /user-accounts/new refusal toast with field error",
                        () -> userAccountCreated(platformHost, "Sam Staff", "sam.staff@example.test",
                                "Er bestaat al een account")),
                state("UC-010 NFR-008 /invitation password refused", () -> invitationPasswordRefused(newPage())),
                state("UC-010 NFR-008 /invitation Second Factor setup", () -> invitationSetUp(newPage())),
                state("UC-010 NFR-008 /invitation wrong code", () -> {
                    Page page = invitationSetUp(newPage());
                    wrongCode(page);
                    return page;
                }),
                state("UC-010 NFR-008 /invitation recovery codes", () -> {
                    Page page = invitationSetUp(newPage());
                    enableSecondFactor(page);
                    return page;
                }),
                state("UC-010 NFR-008 /invitation Passkey name", () -> {
                    Page page = newPage();
                    passkeyDevice(page);
                    open(page, "/invitation/nfr008-pepijn");
                    button(page, "Een passkey gebruiken").click();
                    page.locator("#passkey-name").waitFor();
                    return page;
                }),
                state("UC-011 NFR-008 /sign-in invalid email address", () -> {
                    Page page = newPage();
                    open(page, "/sign-in");
                    field(page, "E-mailadres").fill("geen-adres");
                    page.keyboard().press("Enter");
                    page.getByText("Geef een geldig e-mailadres in").first().waitFor();
                    return page;
                }),
                state("UC-011 NFR-008 /sign-in toast", () -> {
                    Page page = newPage();
                    open(page, "/sign-in");
                    // UC-011 BR-005: a failed sign-in shows Toast.error
                    field(page, "E-mailadres").fill("e2e.nobody@example.test");
                    page.keyboard().press("Enter");
                    field(page, "Wachtwoord").fill("not-the-password");
                    page.keyboard().press("Enter");
                    return toast(page, "Aanmelden mislukt");
                }),
                state("UC-011 NFR-008 /sign-in code step", () -> codeStep(newPage())),
                state("UC-011 NFR-008 /sign-in recovery code step", () -> {
                    Page page = codeStep(newPage());
                    button(page, "Herstelcode gebruiken").click();
                    field(page, "Herstelcode").waitFor();
                    return page;
                }),
                state("UC-011 NFR-008 /app no Activity", () -> {
                    Page page = signedIn("noor.niemand@example.test");
                    page.locator("#no-activity").waitFor();
                    return page;
                }),
                state("UC-011 NFR-008 /choose-activity choice", () -> {
                    Page page = signedIn("kris.keuze@example.test");
                    page.locator(".bok-choice").first().waitFor();
                    return page;
                }),
                state("UC-011 NFR-008 /second-factor Platform Host without Second Factor", () -> {
                    Page page = signedIn("hans.hostmans@example.test");
                    page.locator("#second-factor-required").waitFor();
                    return page;
                }),
                state("UC-016 NFR-008 /app activity selector", () -> {
                    Page page = signedIn("kris.keuze@example.test");
                    open(page, "/choose-activity");
                    page.locator(".bok-choice", new Page.LocatorOptions().setHasText("Toegankelijkheidsweekend 2027")).click();
                    page.waitForURL(url -> URI.create(url).getPath().equals("/app"));
                    waitUntilIdle(page);
                    page.locator("#activity-selector").click();
                    page.locator("vaadin-select-item").first().waitFor();
                    return page;
                }),
                state("UC-046 NFR-008 /second-factor wrong code", () -> {
                    Page page = signedIn("sofie.instellen@example.test");
                    open(page, "/second-factor");
                    wrongCode(page);
                    return page;
                }),
                state("UC-046 NFR-008 /second-factor recovery codes with success toast", () -> {
                    Page page = signedIn("sofie.instellen@example.test");
                    open(page, "/second-factor");
                    enableSecondFactor(page);
                    toast(page, "Tweestapsverificatie is ingeschakeld");
                    return page;
                }),
                state("UC-047 NFR-008 / mobile menu", () -> {
                    Page page = newPage(new Browser.NewContextOptions().setViewportSize(390, 844));
                    open(page, "/");
                    page.locator("#site-menu-toggle").click();
                    page.locator("#site-menu-toggle[aria-expanded=true]").waitFor();
                    return page;
                }),
                state("UC-047 NFR-008 /voor-de-leiding wallet demo sale", () -> {
                    open(visitor, "/voor-de-leiding");
                    sell(visitor);
                    return visitor;
                }),
                state("UC-047 NFR-008 /voor-de-leiding wallet demo refused sale", () -> {
                    open(visitor, "/voor-de-leiding");
                    visitor.locator("#demo-role-MEMBER").click();
                    // UC-047 BR-005: the balance of € 8,50 pays five drinks of € 1,50, not a sixth
                    for (int sale = 0; sale < 6; sale++) {
                        sell(visitor);
                    }
                    visitor.getByText("Niet genoeg tegoed").first().waitFor();
                    return visitor;
                }),
                state("UC-047 NFR-008 /vragen other question", () -> {
                    open(visitor, "/vragen");
                    visitor.getByText("Welke gegevens vragen jullie bij een aanvraag?").click();
                    visitor.getByText("Alleen de naam van de activiteit").first().waitFor();
                    return visitor;
                }),
                state("UC-047 NFR-008 /hoe-het-werkt other step", () -> {
                    open(visitor, "/hoe-het-werkt");
                    visitor.locator("#how-step-3").click();
                    visitor.getByText("Stap 3 van 5").first().waitFor();
                    return visitor;
                }),
                state("UC-048 NFR-008 /account with Second Factor and Passkey", () -> ownAccount()),
                state("UC-048 NFR-008 /account confirmation dialog", () -> {
                    Page page = ownAccount();
                    button(page, "Verwijderen").click();
                    page.getByText("Bevestig dat jij het bent").first().waitFor();
                    return page;
                }),
                state("UC-048 NFR-008 /account change password with wrong password", () -> {
                    Page page = ownAccount();
                    button(page, "Wachtwoord wijzigen").click();
                    field(page, "Huidig wachtwoord").fill("niet-het-wachtwoord");
                    button(page, "Wachtwoord opslaan").click();
                    page.getByText("Het wachtwoord is niet juist.").first().waitFor();
                    return page;
                }),
                state("UC-048 NFR-008 /account replace Second Factor with wrong code", () -> {
                    Page page = ownAccount();
                    button(page, "Tweestapsverificatie vervangen").click();
                    wrongCode(page);
                    return page;
                }),
                state("UC-048 NFR-008 /account Passkey name missing", () -> {
                    Page page = ownAccount();
                    button(page, "Naam wijzigen").click();
                    page.locator("#passkey-name input").fill("");
                    button(page, "Naam opslaan").click();
                    page.getByText("Geef de passkey een naam").first().waitFor();
                    return page;
                }),
                state("UC-048 NFR-008 /account new Passkey name", () -> {
                    Page page = ownAccount();
                    passkeyDevice(page);
                    button(page, "Passkey toevoegen").click();
                    page.locator("#passkey-name").waitFor();
                    return page;
                }),
                state("UC-048 NFR-008 /account new recovery codes", () -> {
                    Page page = ownAccount();
                    button(page, "Nieuwe herstelcodes maken").click();
                    page.locator("#recovery-codes-panel").waitFor();
                    return page;
                }),
                state("UC-048 NFR-008 /account email address success toast",
                        () -> emailChange("mats.nieuw@example.test", "We hebben een bevestigingslink gestuurd")),
                state("UC-048 NFR-008 /account email address refusal toast", () -> withEmailRefused(
                        () -> emailChange("mats.anders@example.test", "De bevestigingsmail kon niet"))),
                state("UC-049 NFR-008 /platform-hosts/new confirmation dialog",
                        () -> grantChosen(platformHost, "Gwen Grant")),
                state("UC-049 NFR-008 /platform-hosts/new success toast", () -> {
                    grantChosen(platformHost, "Gwen Grant");
                    button(platformHost, "Bevestigen").click();
                    toast(platformHost, "is nu Platform Host.");
                    return platformHost;
                }),
                state("UC-049 NFR-008 /platform-hosts/new warning toast", () -> withEmailRefused(() -> {
                    grantChosen(platformHost, "Gijs Grant");
                    button(platformHost, "Bevestigen").click();
                    toast(platformHost, "de e-mail kon niet verstuurd worden");
                    return platformHost;
                })),
                state("UC-049 NFR-008 /platform-hosts/new refusal toast", () -> {
                    found(platformHost, "/platform-hosts/new", "#platform-host-search", "Hugo Host");
                    platformHost.locator("#grant-platform-host").click();
                    toast(platformHost, "is al Platform Host");
                    return platformHost;
                }),
                state("UC-051 NFR-008 /second-factor-reset dialog", () -> {
                    found(platformHost, "/second-factor-reset", "#reset-second-factor-search", "Sam Staff");
                    platformHost.locator("#reset-second-factor").click();
                    platformHost.locator("vaadin-confirm-dialog-overlay").waitFor();
                    return platformHost;
                }),
                state("UC-051 NFR-008 /second-factor-reset success toast", () -> secondFactorReset(platformHost,
                        "Ruben Reset", "is gereset.")),
                state("UC-051 NFR-008 /second-factor-reset warning toast", () -> withEmailRefused(
                        () -> secondFactorReset(platformHost, "Roos Reset", "de e-mail kon niet verstuurd worden"))),
                state("UC-051 NFR-008 /second-factor-reset refusal toast", () -> {
                    found(platformHost, "/second-factor-reset", "#reset-second-factor-search", "Gina Geen");
                    platformHost.locator("#reset-second-factor").click();
                    toast(platformHost, "heeft geen tweestapsverificatie ingesteld");
                    return platformHost;
                }));
    }

    /** A state of a view: shows it, and returns the page that shows it. */
    private interface Shown {
        Page show();
    }

    // a state opens its route anew, so that what an earlier state left open, such as a dialog, is gone
    private static DynamicTest state(String name, Shown state) {
        return DynamicTest.dynamicTest(name, () -> check(state.show(), name));
    }

    private Page requestFormWithErrors(Page page, String path) {
        open(page, path);
        field(page, "Naam van de activiteit").fill("");
        button(page, "Aanvraag indienen").click();
        page.getByText("Vul dit veld in").first().waitFor();
        return page;
    }

    // UC-001 steps 3-5 and A1: the details of a request; in the application the rest is prefilled
    private Page requestSubmitted(Page page, String path, String contactEmail, String message) {
        open(page, path);
        field(page, "Naam van de activiteit").fill("Toegankelijkheidsweekend");
        field(page, "Locatie").fill("Kampplaats Lommel");
        date(page, "Geplande startdatum", 2028, 8, 10);
        date(page, "Geplande einddatum", 2028, 8, 12);
        if (contactEmail != null) {
            field(page, "Voorgestelde verantwoordelijke").fill("Toon Toegang");
            field(page, "E-mailadres voor contact").fill(contactEmail);
        }
        button(page, "Aanvraag indienen").click();
        return toast(page, message);
    }

    // UC-002 steps 3-4
    private Page requestDetails(Page page) {
        open(page, "/activity-registration-requests");
        page.locator("vaadin-grid-cell-content", new Page.LocatorOptions().setHasText("Toegankelijkheidskamp KSA"))
                .first().click();
        page.locator("#decision-explanation").waitFor();
        return page;
    }

    // UC-002 steps 5-8 and A4: approved, the email not sent, and the offer to appoint the Primary Supervisor
    private Page requestApproved(Page page) {
        requestDetails(page);
        page.locator("#decision-explanation textarea").fill("Welkom op het platform.");
        button(page, "Goedkeuren").click();
        toast(page, "kon niet verstuurd worden");
        page.locator("#appoint-new-activity").waitFor();
        return page;
    }

    // UC-002 A3: every request that still waits is rejected, so none is left
    private Page noPendingRequest(Page page) {
        open(page, "/activity-registration-requests");
        Locator none = page.locator("#no-pending-requests");
        for (int request = 0; request < 20 && !none.isVisible(); request++) {
            // the period of a request, "<start> – <end>", is in no header
            page.locator("#pending-requests vaadin-grid-cell-content", new Page.LocatorOptions().setHasText(" – "))
                    .first().click();
            page.locator("#decision-explanation textarea").fill("Test van de toegankelijkheid.");
            button(page, "Afwijzen").click();
            waitUntilIdle(page);
        }
        none.waitFor();
        return page;
    }

    // UC-003 steps 2-5: the confirmation and the offer to appoint the Primary Supervisor
    private Page activityCreated(Page page) {
        open(page, "/activities/new");
        field(page, "Naam van de activiteit").fill("Toegankelijkheidstest 2028");
        field(page, "Locatie").fill("Kampterrein De Heide");
        date(page, "Geplande startdatum", 2028, 9, 1);
        date(page, "Geplande einddatum", 2028, 9, 3);
        button(page, "Activiteit aanmaken").click();
        toast(page, "Activiteit Toegankelijkheidstest 2028 aangemaakt");
        page.locator("#appoint-new-activity").waitFor();
        return page;
    }

    // UC-004 step 1: the list of Activities, filtered while typing
    private Page activityList(Page page) {
        open(page, "/activities/primary-supervisor");
        page.locator("#appoint-activity input").fill("Toegankelijkheidskamp 2027");
        page.locator("vaadin-combo-box-item", new Page.LocatorOptions().setHasText("Toegankelijkheidskamp 2027"))
                .waitFor();
        return page;
    }

    // UC-004 step 1 and A4: an Activity with a Primary Supervisor, and the choice of the remaining access
    private Page activityWithPrimarySupervisor(Page page) {
        activityList(page);
        page.locator("vaadin-combo-box-item", new Page.LocatorOptions().setHasText("Toegankelijkheidskamp 2027"))
                .click();
        page.locator("#former-access").waitFor();
        page.locator("#appoint-activity:not([opened])").waitFor();
        return page;
    }

    // UC-004 step 2
    private Page personStep(Page page) {
        activityWithPrimarySupervisor(page);
        page.locator("vaadin-radio-button", new Page.LocatorOptions().setHasText("Leiding van de activiteit"))
                .click();
        button(page, "Volgende").click();
        page.locator("#account-search").waitFor();
        return page;
    }

    // UC-004 step 2, BR-007: the search of every User Account
    private Page searchedPerson(Page page) {
        personStep(page);
        page.locator("#account-search input").fill("Ada Aanstelling");
        page.locator("vaadin-grid-cell-content", new Page.LocatorOptions().setHasText("ada.aanstelling@example.test"))
                .waitFor();
        return page;
    }

    // UC-004 step 3
    private Page summary(Page page) {
        searchedPerson(page);
        page.locator("vaadin-grid-cell-content", new Page.LocatorOptions().setHasText("ada.aanstelling@example.test"))
                .click();
        button(page, "Volgende").click();
        page.locator("#summary-person").waitFor();
        return page;
    }

    private Page userAccountCreated(Page page, String name, String email, String message) {
        open(page, "/user-accounts/new");
        field(page, "Naam").fill(name);
        field(page, "E-mailadres").fill(email);
        button(page, "Account aanmaken").click();
        return toast(page, message);
    }

    // UC-010 A2 step 1: a password of fewer than 12 characters
    private Page invitationPasswordRefused(Page page) {
        open(page, "/invitation/nfr008-iben");
        field(page, "Wachtwoord").fill("te-kort");
        button(page, "Verder").click();
        page.getByText("Het wachtwoord is minimaal 12 tekens.").first().waitFor();
        return page;
    }

    // UC-010 A2 step 2: the setup of UC-046 steps 1 to 4
    private Page invitationSetUp(Page page) {
        open(page, "/invitation/nfr008-iben");
        field(page, "Wachtwoord").fill("Toegankelijk-Kamp-2027!");
        button(page, "Verder").click();
        page.locator("#second-factor-secret").waitFor();
        return page;
    }

    // UC-046 A1
    private static Page wrongCode(Page page) {
        field(page, "Verificatiecode").fill("000000");
        button(page, "Inschakelen").click();
        page.getByText("De verificatiecode is ongeldig.").first().waitFor();
        return page;
    }

    // UC-046 steps 3-5: the code of the secret shown, and the Recovery Codes (BR-004)
    private static Page enableSecondFactor(Page page) {
        String secret = page.locator("#second-factor-secret").textContent().replace(" ", "");
        field(page, "Verificatiecode").fill(SignInSteps.code(secret, 0));
        button(page, "Inschakelen").click();
        page.locator("#recovery-codes-panel").waitFor();
        return page;
    }

    // UC-011 A2 step 3: the code of the Second Factor after the password
    private Page codeStep(Page page) {
        open(page, "/sign-in");
        field(page, "E-mailadres").fill("sam.staff@example.test");
        page.keyboard().press("Enter");
        field(page, "Wachtwoord").fill(TEST_PASSWORD);
        page.keyboard().press("Enter");
        field(page, "Verificatiecode").waitFor();
        return page;
    }

    // UC-047 BR-005: a sale of the first product
    private static Page sell(Page page) {
        page.locator("#demo-product-1").click();
        button(page, "Verkoop frisdrank voor € 1,50").click();
        page.locator("#demo-message:not(:empty)").waitFor();
        return page;
    }

    // UC-048 step 2 for Mats Mijn, with a password, a Second Factor and a Passkey
    private Page ownAccount() {
        Page page = signedIn("mats.mijn@example.test");
        open(page, "/account");
        page.locator("#account-password").waitFor();
        return page;
    }

    // UC-048 A10, A16
    private Page emailChange(String email, String message) {
        Page page = ownAccount();
        field(page, "E-mailadres").fill(email);
        button(page, "E-mailadres wijzigen").click();
        return toast(page, message);
    }

    // UC-049 steps 1-2: the User Account found, chosen, and the confirmation asked
    private Page grantChosen(Page page, String name) {
        found(page, "/platform-hosts/new", "#platform-host-search", name);
        page.locator("#grant-platform-host").click();
        page.locator("vaadin-confirm-dialog-overlay").waitFor();
        return page;
    }

    // UC-051 steps 1-5
    private Page secondFactorReset(Page page, String name, String message) {
        found(page, "/second-factor-reset", "#reset-second-factor-search", name);
        page.locator("#reset-second-factor").click();
        button(page, "Bevestigen").click();
        return toast(page, message);
    }

    // UC-049, UC-051 step 1: a User Account searched by name and selected
    private void found(Page page, String path, String search, String name) {
        open(page, path);
        page.locator(search + " input").fill(name);
        page.locator("vaadin-grid-cell-content", new Page.LocatorOptions().setHasText(name)).first().click();
        waitUntilIdle(page);
    }

    // UC-016 step 4: the Activity chosen in the selector of the navigation
    private static void switchActivity(Page page, String activity) {
        page.locator("#activity-selector").click();
        page.locator("vaadin-select-item", new Page.LocatorOptions().setHasText(activity)).click();
        waitUntilIdle(page);
    }

    private static Page toast(Page page, String text) {
        page.locator("vaadin-notification-card", new Page.LocatorOptions().setHasText(text)).first().waitFor();
        return page;
    }

    private static Locator field(Page page, String label) {
        return page.getByLabel(label, new Page.GetByLabelOptions().setExact(true));
    }

    private static Locator button(Page page, String name) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(name).setExact(true));
    }

    // a date in the format the date picker shows in the language of the browser
    private static void date(Page page, String label, int year, int month, int day) {
        // set the value, not typed text: typing can leave the picker's popup open, which hides the page from screen readers
        field(page, label).evaluate("(input, date) => input.closest('vaadin-date-picker').value = date",
                "%04d-%02d-%02d".formatted(year, month, day));
        waitUntilIdle(page);
    }

    // UC-048 A5, UC-010 A1: a device that creates a Passkey without asking, as the WebAuthn tests of Chromium do
    private static void passkeyDevice(Page page) {
        CDPSession session = page.context().newCDPSession(page);
        session.send("WebAuthn.enable");
        JsonObject options = new JsonObject();
        options.addProperty("protocol", "ctap2");
        options.addProperty("transport", "internal");
        options.addProperty("hasResidentKey", true);
        options.addProperty("hasUserVerification", true);
        options.addProperty("isUserVerified", true);
        options.addProperty("automaticPresenceSimulation", true);
        JsonObject authenticator = new JsonObject();
        authenticator.add("options", options);
        session.send("WebAuthn.addVirtualAuthenticator", authenticator);
    }

    // UC-002 A4, UC-009 A3, UC-001 A4, UC-048 A16, UC-049 A5, UC-051 A5: the Email Service does not accept the email
    private Page withEmailRefused(Shown state) {
        Mockito.doThrow(new MailSendException("refused")).when(mailSender)
                .send(Mockito.any(MimeMessagePreparator.class));
        try {
            return state.show();
        }
        finally {
            Mockito.reset(mailSender);
        }
    }

    // the Staff Users the states sign in, each once, with the test password and, when set up, the Second Factor
    private final Map<String, Page> signedIn = new HashMap<>();

    private Page signedIn(String email) {
        return signedIn.computeIfAbsent(email, address -> signedIn(address, !WITHOUT_SECOND_FACTOR.contains(address)));
    }

    private static final List<String> WITHOUT_SECOND_FACTOR = List.of("sofie.instellen@example.test",
            "hans.hostmans@example.test");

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
        return newPage(new Browser.NewContextOptions());
    }

    private static Page newPage(Browser.NewContextOptions options) {
        Page page = browser.newContext(options.setReducedMotion(ReducedMotion.REDUCE)).newPage();
        PAGES.add(page);
        return page;
    }

    private static final List<Page> PAGES = new ArrayList<>();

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
