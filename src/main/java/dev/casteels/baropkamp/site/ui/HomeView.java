package dev.casteels.baropkamp.site.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import dev.casteels.baropkamp.account.ui.SignInView;
import dev.casteels.baropkamp.booking.ui.ActivityRegistrationRequestView;
import dev.casteels.baropkamp.ui.Bok;
import org.springframework.beans.factory.annotation.Value;

/**
 * UC-047 Visit Public Website: the home page, which explains what the platform does for the Supervisors and
 * Members of an Activity and leads to the request form, the sign-in and the Privacy Information.
 */
@Route("")
@AnonymousAllowed
public class HomeView extends VerticalLayout implements HasDynamicTitle {

    public HomeView(@Value("${baropkamp.platform.contact-email}") String contactEmail) {
        setPadding(false);
        setSpacing(false);
        addClassName("bok-site");

        // UC-047 BR-002: "Activiteit aanvragen" is the main choice; "Aanmelden" leads to the sign-in
        Button request = new Button(getTranslation("home.request"),
                event -> getUI().ifPresent(ui -> ui.navigate(ActivityRegistrationRequestView.class)));
        request.setId("home-request");
        request.addThemeVariants(ButtonVariant.PRIMARY);
        Button signIn = new Button(getTranslation("home.sign-in"),
                event -> getUI().ifPresent(ui -> ui.navigate(SignInView.class)));
        signIn.setId("home-sign-in");

        Div header = new Div(Bok.brand(), signInLink());
        header.addClassName("bok-site-header");

        // UC-047 BR-001: the content of the home page, for the leaders only
        Paragraph subline = new Paragraph(getTranslation("home.subline"));
        subline.addClassName("bok-lead");
        Div hero = new Div(new H1(getTranslation("home.tagline")), subline, Bok.actions(request, signIn));
        hero.addClassName("bok-site-hero");

        Div steps = new Div(step(1), step(2), step(3));
        steps.addClassName("bok-site-steps");

        Div leaders = new Div();
        leaders.addClassName("bok-site-list");
        for (int i = 1; i <= 3; i++) {
            leaders.add(new Paragraph(getTranslation("home.leaders." + i)));
        }

        RouterLink privacyLink = new RouterLink(getTranslation("home.privacy.link"), PrivacyView.class);
        privacyLink.setId("home-privacy");

        Div faq = new Div();
        faq.addClassName("bok-site-faq");
        for (int i = 1; i <= 3; i++) {
            Div item = new Div(new H3(getTranslation("home.faq." + i + ".question")),
                    new Paragraph(getTranslation("home.faq." + i + ".answer")));
            item.addClassName("bok-site-faq-item");
            faq.add(item);
        }

        Div content = new Div(hero,
                section("home.how.title", steps),
                section("home.leaders.title", leaders),
                section("home.privacy.title", new Paragraph(getTranslation("home.privacy.text")), privacyLink),
                section("home.faq.title", faq),
                footer(getTranslation("privacy.title"), getTranslation("footer.contact"), contactEmail));
        content.addClassName("bok-site-content");
        add(header, content);
    }

    private Component signInLink() {
        RouterLink link = new RouterLink(getTranslation("home.sign-in"), SignInView.class);
        link.addClassName("bok-site-sign-in");
        return link;
    }

    private Component step(int number) {
        Span badge = new Span(String.valueOf(number));
        badge.addClassName("bok-site-step-number");
        Div step = new Div(badge, new H3(getTranslation("home.how." + number + ".title")),
                new Paragraph(getTranslation("home.how." + number + ".text")));
        step.addClassName("bok-card");
        step.addClassName("bok-site-step");
        return step;
    }

    private Component section(String titleKey, Component... content) {
        Div section = new Div(new H2(getTranslation(titleKey)));
        section.add(content);
        section.addClassName("bok-site-section");
        return section;
    }

    /** UC-047 BR-001: the footer links the Privacy Information and the contact address (FR-123). */
    static Component footer(String privacyLabel, String contactLabel, String contactEmail) {
        RouterLink privacy = new RouterLink(privacyLabel, PrivacyView.class);
        Anchor contact = new Anchor("mailto:" + contactEmail, contactLabel);
        contact.setId("footer-contact");
        Div links = new Div(privacy, contact);
        links.addClassName("bok-site-footer-links");
        Div footer = new Div(new Span("Bar op Kamp"), links);
        footer.addClassName("bok-site-footer");
        return footer;
    }

    @Override
    public String getPageTitle() {
        return "Bar op Kamp";
    }
}
