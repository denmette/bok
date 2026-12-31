package dev.casteels.baropkamp.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;

/**
 * The building blocks of the Bar op Kamp design system for Vaadin views: the brand, cards and alerts. Their styles
 * are in {@code styles.css}.
 */
public final class Bok {

    private static final String TENT = "<svg viewBox=\"0 0 24 24\" aria-hidden=\"true\">"
            + "<path d=\"M12 3 2 21h20L12 3z\"/><path d=\"m12 13-4 8M12 13l4 8\"/></svg>";

    /** The kinds of alert, each with its colour and icon. */
    public enum Alert {
        SUCCESS("bok-alert-success", VaadinIcon.CHECK_CIRCLE_O),
        WARNING("bok-alert-warning", VaadinIcon.WARNING),
        DANGER("bok-alert-danger", VaadinIcon.EXCLAMATION_CIRCLE_O),
        INFO("bok-alert-info", VaadinIcon.INFO_CIRCLE_O);

        private final String className;
        private final VaadinIcon icon;

        Alert(String className, VaadinIcon icon) {
            this.className = className;
            this.icon = icon;
        }
    }

    private Bok() {
    }

    /** The logo: the tent and the name. */
    public static Component brand() {
        Span name = new Span();
        name.setText(name.getTranslation("site.name"));
        Span brand = new Span(new Html(TENT), name);
        brand.addClassName("bok-brand");
        return brand;
    }

    /** A white card on the cream page. */
    public static Div card(Component... content) {
        Div card = new Div(content);
        card.addClassName("bok-card");
        return card;
    }

    /**
     * An alert with an icon, the message and an optional action; it is hidden while its message paragraph is empty.
     */
    public static Div alert(Alert kind, Component message, Component... actions) {
        Div body = new Div(message);
        body.addClassName("bok-alert-body");
        Div alert = new Div(kind.icon.create(), body);
        alert.add(actions);
        alert.addClassNames("bok-alert", kind.className);
        alert.getElement().setAttribute("role", kind == Alert.DANGER ? "alert" : "status");
        return alert;
    }

    /**
     * NFR-008: Vaadin 25.4.1 leaves the list of a ComboBox (role listbox) without a name; this names it after the
     * label of the ComboBox. shortcut: our own fix, remove once Vaadin names its scroller.
     */
    public static <T> ComboBox<T> namedList(ComboBox<T> comboBox) {
        comboBox.addAttachListener(event -> comboBox.getElement().executeJs("""
                const name = () => this.querySelector(':scope > [slot=overlay]')?.setAttribute('aria-label', $0);
                name();
                new MutationObserver(name).observe(this, {childList: true});""", comboBox.getLabel()));
        return comboBox;
    }

    /** The row of actions at the bottom of a card. */
    public static Div actions(Component... buttons) {
        Div actions = new Div(buttons);
        actions.addClassName("bok-card-actions");
        return actions;
    }
}
