package dev.casteels.baropkamp.site.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import dev.casteels.baropkamp.booking.ui.ActivityRegistrationRequestView;
import dev.casteels.baropkamp.ui.Bok;

/**
 * UC-047 Visit Public Website: the home page, which explains what the platform does for the Supervisors and
 * Members of an Activity and leads to the request form, the other pages and the Privacy Information.
 */
@Route(value = "", layout = PublicSiteLayout.class)
@AnonymousAllowed
public class HomeView extends Div implements HasDynamicTitle {

    public HomeView() {
        addClassName("bok-site-content");
        // UC-047 BR-001: the content of the home page, for the leaders only
        add(hero(), steps(), staffUsers(), privacy(), ready());
    }

    private Component hero() {
        Span label = new Span(getTranslation("home.label"));
        label.addClassName("bok-site-label");
        Paragraph subline = new Paragraph(getTranslation("home.subline"));
        subline.addClassName("bok-lead");
        // UC-047 BR-002: "Activiteit aanvragen" is the main choice
        Button request = requestButton("home-request");
        Button how = new Button(getTranslation("home.how-button"), event -> navigate(HowItWorksView.class));
        how.setId("home-how");
        Div text = new Div(label, new H1(getTranslation("home.tagline")), subline, Bok.actions(request, how));
        text.addClassName("bok-site-hero-text");

        Span check = new Span(VaadinIcon.CHECK.create());
        check.addClassName("bok-site-example-icon");
        Span sale = new Span(getTranslation("home.example.sale"));
        Span balance = new Span(getTranslation("home.example.balance"));
        balance.addClassName("bok-amount");
        Div example = new Div(check, new Div(sale, balance));
        example.addClassNames("bok-site-example", "bok-float");
        Div art = new Div(Drawings.camp(), example);
        art.addClassName("bok-site-hero-art");

        Div hero = new Div(text, art);
        hero.addClassName("bok-site-hero");
        return hero;
    }

    private Component steps() {
        Div steps = new Div();
        steps.addClassName("bok-site-steps");
        for (int i = 1; i <= 3; i++) {
            Span number = new Span(String.valueOf(i));
            number.addClassName("bok-site-step-number");
            Div step = new Div(number, new H3(getTranslation("home.how." + i + ".title")),
                    new Paragraph(getTranslation("home.how." + i + ".text")));
            step.addClassNames("bok-card", "bok-site-step", "bok-lift");
            steps.add(step);
        }
        RouterLink all = new RouterLink(getTranslation("home.how.all") + " →", HowItWorksView.class);
        all.setId("home-how-all");
        all.addClassName("bok-site-more");
        return section(new H2(getTranslation("home.how.title")), steps, all);
    }

    private Component staffUsers() {
        Div list = new Div();
        list.addClassName("bok-site-list");
        for (int i = 1; i <= 3; i++) {
            list.add(new Paragraph(getTranslation("home.staff." + i)));
        }
        Button demo = new Button(getTranslation("home.staff.demo"), event -> navigate(ForStaffUsersView.class));
        demo.setId("home-demo");
        demo.addClassName("bok-site-yellow-button");
        Div text = new Div(new H2(getTranslation("home.staff.title")), list, demo);
        text.addClassName("bok-site-band-text");

        Div tiles = new Div(tile(1), tile(2));
        tiles.addClassName("bok-site-tiles");
        Div band = new Div(text, tiles);
        band.addClassName("bok-site-band");
        return section(band);
    }

    private Component tile(int number) {
        Span label = new Span(getTranslation("home.staff.tile." + number + ".label"));
        Span value = new Span(getTranslation("home.staff.tile." + number + ".value"));
        value.addClassName("bok-site-tile-value");
        Div tile = new Div(label, value);
        tile.addClassName("bok-site-tile");
        return tile;
    }

    private Component privacy() {
        RouterLink link = new RouterLink(getTranslation("home.privacy.link"), PrivacyView.class);
        link.setId("home-privacy");
        Div text = new Div(new H2(getTranslation("home.privacy.title")),
                new Paragraph(getTranslation("home.privacy.text")), link);
        text.addClassName("bok-site-privacy-text");
        Div row = new Div(Drawings.shield(), text);
        row.addClassName("bok-site-privacy-row");
        return section(row);
    }

    private Component ready() {
        Div text = new Div(new H2(getTranslation("home.ready.title")),
                new Paragraph(getTranslation("home.ready.text")));
        Div ready = new Div(text, requestButton("home-ready-request"));
        ready.addClassName("bok-site-ready");
        return section(ready);
    }

    private Button requestButton(String id) {
        Button request = new Button(getTranslation("site.request"),
                event -> navigate(ActivityRegistrationRequestView.class));
        request.setId(id);
        request.addThemeVariants(ButtonVariant.PRIMARY);
        return request;
    }

    private static Component section(Component... content) {
        Div section = new Div(content);
        section.addClassNames("bok-site-section", "bok-reveal");
        return section;
    }

    private void navigate(Class<? extends Component> view) {
        getUI().ifPresent(ui -> ui.navigate(view));
    }

    @Override
    public String getPageTitle() {
        return getTranslation("site.name");
    }
}
