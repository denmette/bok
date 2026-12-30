package dev.casteels.baropkamp.site.ui;

import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * UC-047 A5: the page "Veelgestelde vragen".
 */
@Route(value = "vragen", layout = PublicSiteLayout.class)
@AnonymousAllowed
public class FrequentlyAskedQuestionsView extends Div implements HasDynamicTitle {

    /** The number of questions, each with its texts faq.N.question and faq.N.answer. */
    static final int QUESTIONS = 6;

    public FrequentlyAskedQuestionsView() {
        addClassNames("bok-site-content", "bok-site-narrow");
        Paragraph lead = new Paragraph(getTranslation("faq.lead"));
        lead.addClassName("bok-lead");
        Div intro = new Div(new H1(getTranslation("faq.title")), lead);
        intro.addClassName("bok-site-intro");

        // UC-047 BR-006: the questions, of which one at a time is open, the first at the start
        Accordion questions = new Accordion();
        questions.setId("faq-questions");
        questions.addClassName("bok-site-faq");
        // NFR-008: the questions are headings under the H1 of the page
        questions.setHeadingLevel(2);
        for (int i = 1; i <= QUESTIONS; i++) {
            questions.add(getTranslation("faq." + i + ".question"), new Paragraph(getTranslation("faq." + i + ".answer")));
        }
        questions.open(0);
        add(intro, questions);
    }

    @Override
    public String getPageTitle() {
        return getTranslation("faq.title");
    }
}
