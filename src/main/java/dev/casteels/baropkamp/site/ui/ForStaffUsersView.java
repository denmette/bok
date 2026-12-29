package dev.casteels.baropkamp.site.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * UC-047 A4: the page "Voor de leiding", what the platform offers the Staff Users, with the demo of a Wallet.
 */
@Route(value = "voor-de-leiding", layout = PublicSiteLayout.class)
@AnonymousAllowed
public class ForStaffUsersView extends Div implements HasDynamicTitle {

    private static final VaadinIcon[] ICONS = { VaadinIcon.CART_O, VaadinIcon.WALLET, VaadinIcon.BAR_CHART,
            VaadinIcon.SHIELD };

    public ForStaffUsersView() {
        addClassName("bok-site-content");
        Paragraph lead = new Paragraph(getTranslation("staff.lead"));
        lead.addClassName("bok-lead");
        Div intro = new Div(new H1(getTranslation("staff.title")), lead);
        intro.addClassName("bok-site-intro");

        // UC-047 BR-005: the four blocks for the leaders
        Div blocks = new Div();
        blocks.addClassName("bok-site-features");
        for (int i = 1; i <= ICONS.length; i++) {
            blocks.add(block(i));
        }

        Paragraph demoLead = new Paragraph(getTranslation("demo.lead"));
        demoLead.addClassName("bok-site-demo-lead");
        Div demo = new Div(new H2(getTranslation("demo.title")), demoLead, new WalletDemo());
        demo.addClassNames("bok-site-demo", "bok-reveal");
        add(intro, blocks, demo);
    }

    private Component block(int number) {
        Span icon = new Span(ICONS[number - 1].create());
        icon.addClassNames("bok-site-feature-icon", "bok-site-feature-icon-" + number);
        Div block = new Div(icon, new H3(getTranslation("staff." + number + ".title")),
                new Paragraph(getTranslation("staff." + number + ".text")));
        block.addClassNames("bok-card", "bok-lift", "bok-reveal");
        return block;
    }

    @Override
    public String getPageTitle() {
        return getTranslation("site.menu.staff");
    }
}
