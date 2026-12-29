package dev.casteels.baropkamp.site.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.ArrayList;
import java.util.List;

/**
 * UC-047 A3: the page "Hoe het werkt", the road from the request to the closing of an Activity in five steps.
 */
@Route(value = "hoe-het-werkt", layout = PublicSiteLayout.class)
@AnonymousAllowed
public class HowItWorksView extends Div implements HasDynamicTitle {

    private static final int STEPS = 5;

    private final List<NativeButton> choices = new ArrayList<>();
    private final Div drawing = new Div();
    private final Paragraph position = new Paragraph();
    private final H2 title = new H2();
    private final Paragraph text = new Paragraph();
    private final Button previous = new Button(getTranslation("how.previous"));
    private final Button next = new Button(getTranslation("how.next"));
    private int step;

    public HowItWorksView() {
        addClassName("bok-site-content");
        Paragraph lead = new Paragraph(getTranslation("how.lead"));
        lead.addClassName("bok-lead");
        Div intro = new Div(new H1(getTranslation("how.title")), lead);
        intro.addClassName("bok-site-intro");

        Div list = new Div();
        list.addClassName("bok-site-step-choices");
        for (int i = 1; i <= STEPS; i++) {
            int number = i;
            Span badge = new Span(String.valueOf(i));
            badge.addClassName("bok-site-step-number");
            Span name = new Span(getTranslation("how." + i + ".title"));
            name.addClassName("bok-site-step-title");
            Span shortLine = new Span(getTranslation("how." + i + ".short"));
            shortLine.addClassName("bok-site-step-short");
            NativeButton choice = new NativeButton("", event -> show(number));
            choice.add(badge, new Span(name, shortLine));
            choice.setId("how-step-" + i);
            choice.addClassName("bok-site-step-choice");
            choices.add(choice);
            list.add(choice);
        }

        position.setId("how-position");
        position.addClassName("bok-site-step-position");
        title.setId("how-title");
        text.setId("how-text");
        previous.setId("how-previous");
        previous.addClickListener(event -> show(step - 1));
        next.setId("how-next");
        next.addClickListener(event -> show(step + 1));
        drawing.addClassName("bok-site-step-drawing");
        Div buttons = new Div(previous, next);
        buttons.addClassName("bok-site-step-buttons");
        Div panel = new Div(drawing, position, title, text, buttons);
        panel.addClassName("bok-site-step-panel");

        Div columns = new Div(list, panel);
        columns.addClassName("bok-site-columns");
        add(intro, columns);
        show(1);
    }

    // UC-047 BR-004: the chosen step is marked and shows its drawing, position, title and text
    private void show(int number) {
        step = number;
        for (int i = 0; i < STEPS; i++) {
            boolean chosen = i == number - 1;
            choices.get(i).setClassName("bok-site-step-chosen", chosen);
            choices.get(i).getElement().setAttribute("aria-pressed", String.valueOf(chosen));
        }
        drawing.removeAll();
        drawing.add(Drawings.step(number));
        position.setText(getTranslation("how.position", number));
        title.setText(getTranslation("how." + number + ".title"));
        text.setText(getTranslation("how." + number + ".text"));
        // UC-047 BR-004: "Vorige" not at step 1, "Volgende" not at step 5
        previous.setEnabled(number > 1);
        next.setEnabled(number < STEPS);
    }

    @Override
    public String getPageTitle() {
        return getTranslation("site.menu.how");
    }
}
