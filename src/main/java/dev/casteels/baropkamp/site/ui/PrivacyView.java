package dev.casteels.baropkamp.site.ui;

import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import dev.casteels.baropkamp.ui.Bok;
import org.springframework.beans.factory.annotation.Value;

/**
 * UC-036 Read Privacy Information: the Privacy Information in Dutch, open to everyone.
 */
// UC-036 step 1: the Privacy Information is also reached from the operational application
@Menu(title = "navigation.privacy", order = 9, icon = "vaadin:shield")
@Route("privacy")
@AnonymousAllowed
public class PrivacyView extends VerticalLayout implements HasDynamicTitle {

    // UC-036 BR-003: the sections of the text and the number of paragraphs in each
    private static final String[][] SECTIONS = { { "collected", "3" }, { "participants", "1" }, { "access", "1" },
            { "retention", "7" }, { "location", "1" }, { "cookies", "5" } };

    public PrivacyView(@Value("${baropkamp.platform.contact-email}") String contactEmail) {
        setPadding(false);
        setSpacing(false);
        addClassName("bok-site");

        RouterLink home = new RouterLink("", HomeView.class);
        home.add(Bok.brand());
        Div header = new Div(home);
        header.addClassName("bok-site-header");

        // UC-036 BR-001, BR-003: the content of the Privacy Information, in plain language
        Paragraph intro = new Paragraph(getTranslation("privacy.intro"));
        intro.addClassName("bok-lead");
        Div card = new Div(new H1(getTranslation("privacy.title")), intro);
        card.addClassName("bok-card");
        card.addClassName("bok-site-privacy");
        for (String[] section : SECTIONS) {
            card.add(new H2(getTranslation("privacy." + section[0] + ".title")));
            int paragraphs = Integer.parseInt(section[1]);
            if (paragraphs == 1) {
                card.add(new Paragraph(getTranslation("privacy." + section[0] + ".1")));
            }
            else {
                UnorderedList list = new UnorderedList();
                for (int i = 1; i <= paragraphs; i++) {
                    list.add(new ListItem(getTranslation("privacy." + section[0] + "." + i)));
                }
                card.add(list);
            }
        }
        // FR-123: the reader can write to the Platform Host at the contact address of the platform
        card.add(new H2(getTranslation("privacy.questions.title")));
        Anchor address = new Anchor("mailto:" + contactEmail, contactEmail);
        address.setId("privacy-contact");
        card.add(new Paragraph(new Text(getTranslation("privacy.questions.1") + " "), address, new Text(".")));
        Div content = new Div(card, HomeView.footer(getTranslation("privacy.title"), getTranslation("footer.contact"),
                contactEmail));
        content.addClassName("bok-site-content");
        add(header, content);
    }

    @Override
    public String getPageTitle() {
        return getTranslation("privacy.title");
    }
}
