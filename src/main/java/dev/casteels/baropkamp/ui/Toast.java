package dev.casteels.baropkamp.ui;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

/**
 * The toasts that report the outcome of an action, in the bottom corner where they stack; each one closes with its
 * cross or with Esc and never takes the focus (NFR-008). Their styles are in {@code styles.css}.
 */
public final class Toast {

    // WCAG 2.2.1: a success is no essential information and can be closed; at least 5 seconds to read it
    static final int SUCCESS_DURATION = 8000;

    private Toast() {
    }

    /** A success; it closes by itself after 8 seconds. */
    public static void success(String text) {
        create(text, NotificationVariant.SUCCESS, SUCCESS_DURATION).open();
    }

    /** A warning, such as an email that could not be sent; it stays until it is closed. */
    public static void warning(String text) {
        create(text, NotificationVariant.WARNING, 0).open();
    }

    /** A refusal or a failure; it stays until it is closed and is announced at once. */
    public static void error(String text) {
        Notification notification = create(text, NotificationVariant.ERROR, 0);
        notification.setAssertive(true);
        notification.open();
    }

    /** Closes the toasts still open, once what they reported no longer holds (a later sign-in succeeded). */
    public static void closeAll() {
        UI.getCurrent().getChildren().filter(Notification.class::isInstance).map(Notification.class::cast)
                .forEach(Notification::close);
    }

    private static Notification create(String text, NotificationVariant variant, int duration) {
        Notification notification = new Notification();
        notification.addThemeVariants(variant);
        notification.setDuration(duration);
        notification.setPosition(Notification.Position.BOTTOM_START);
        Button close = new Button(VaadinIcon.CLOSE_SMALL.create(), click -> notification.close());
        close.addThemeVariants(ButtonVariant.TERTIARY);
        close.setAriaLabel(notification.getTranslation("toast.close"));
        close.addClassName("bok-toast-close");
        Div content = new Div(new Span(text), close);
        content.addClassName("bok-toast");
        // on the content: a key event in the toast does not reach the notification element itself
        close.addClickShortcut(Key.ESCAPE).listenOn(content);
        notification.add(content);
        return notification;
    }
}
