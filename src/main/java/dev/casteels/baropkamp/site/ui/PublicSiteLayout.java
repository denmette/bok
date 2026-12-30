package dev.casteels.baropkamp.site.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Nav;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import dev.casteels.baropkamp.account.ui.SignInView;
import dev.casteels.baropkamp.booking.ui.ActivityRegistrationRequestView;
import dev.casteels.baropkamp.ui.Bok;
import org.springframework.beans.factory.annotation.Value;

/**
 * UC-047 BR-003: the menu at the top and the footer of every page of the public website.
 */
@AnonymousAllowed
public class PublicSiteLayout extends Div implements RouterLayout {

    private static final String MENU_OPEN = "bok-site-menu-open";

    private final Header header = new Header();
    private final Button toggle = new Button(VaadinIcon.MENU.create());
    // NFR-008: the page itself is the main landmark
    private final Main page = new Main();

    public PublicSiteLayout(@Value("${baropkamp.platform.contact-email}") String contactEmail) {
        addClassName("bok-site");

        RouterLink brand = new RouterLink("", HomeView.class);
        brand.add(Bok.brand());
        brand.addClassName("bok-site-brand");

        Nav nav = new Nav(link("site.menu.home", HomeView.class), link("site.menu.how", HowItWorksView.class),
                link("site.menu.staff", ForStaffUsersView.class),
                link("site.menu.faq", FrequentlyAskedQuestionsView.class));
        nav.getElement().setAttribute("aria-label", getTranslation("site.menu.label"));
        nav.addClassName("bok-site-nav");

        Button signIn = new Button(getTranslation("site.sign-in"), event -> navigate(SignInView.class));
        signIn.setId("site-sign-in");
        // UC-047 BR-002: "Activiteit aanvragen" is the main choice of every page
        Button request = new Button(getTranslation("site.request"),
                event -> navigate(ActivityRegistrationRequestView.class));
        request.setId("site-request");
        request.addThemeVariants(ButtonVariant.PRIMARY);
        Div menu = new Div(nav, signIn, request);
        menu.setId("site-menu");
        menu.addClassName("bok-site-menu");

        // UC-047 BR-003: on a narrow screen the menu folds into the button "Menu"
        toggle.setId("site-menu-toggle");
        toggle.addClassName("bok-site-menu-toggle");
        toggle.setAriaLabel(getTranslation("site.menu.toggle"));
        toggle.getElement().setAttribute("aria-controls", "site-menu");
        toggle.addClickListener(event -> showMenu(!header.hasClassName(MENU_OPEN)));
        showMenu(false);

        Div bar = new Div(brand, toggle, menu);
        bar.addClassName("bok-site-bar");
        header.add(bar);
        header.addClassName("bok-site-header");
        page.addClassName("bok-site-page");
        add(header, page, footer(contactEmail));
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        page.getElement().removeAllChildren();
        if (content != null) {
            page.getElement().appendChild(content.getElement());
        }
        showMenu(false);
    }

    private void showMenu(boolean open) {
        header.setClassName(MENU_OPEN, open);
        toggle.getElement().setAttribute("aria-expanded", String.valueOf(open));
    }

    private RouterLink link(String key, Class<? extends Component> view) {
        RouterLink link = new RouterLink(getTranslation(key), view);
        link.addClassName("bok-site-nav-link");
        return link;
    }

    private void navigate(Class<? extends Component> view) {
        getUI().ifPresent(ui -> ui.navigate(view));
    }

    // UC-047 BR-003: the footer links the Privacy Information and the contact address (FR-123)
    private Component footer(String contactEmail) {
        RouterLink privacy = new RouterLink(getTranslation("privacy.title"), PrivacyView.class);
        Anchor contact = new Anchor("mailto:" + contactEmail, getTranslation("footer.contact"));
        contact.setId("footer-contact");
        Div links = new Div(privacy, contact);
        links.addClassName("bok-site-footer-links");
        Div inner = new Div(new Span(getTranslation("site.name")), links);
        inner.addClassName("bok-site-footer-inner");
        Footer footer = new Footer(inner);
        footer.addClassName("bok-site-footer");
        return footer;
    }
}
