package dev.casteels.baropkamp.site.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import dev.casteels.baropkamp.Platform;
import dev.casteels.baropkamp.activity.ActivityRoleType;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * UC-047 BR-005: the demo of a Wallet on the page "Voor de leiding". It shows a made-up Participant and keeps
 * nothing: every visitor starts again from the same balance.
 */
class WalletDemo extends Div {

    private static final int START_BALANCE = 850;
    private static final int[] PRICES = { 150, 100, 120 };
    private static final int MOVEMENTS_SHOWN = 5;

    private final Span balanceText = new Span();
    private final Map<ActivityRoleType, NativeButton> roleChoices = new EnumMap<>(ActivityRoleType.class);
    private final List<NativeButton> productChoices = new ArrayList<>();
    private final Button confirm = new Button();
    private final Paragraph message = new Paragraph();
    private final Button topUpFive = new Button(getTranslation("demo.top-up.5"), event -> topUp(500));
    private final Button topUpTen = new Button(getTranslation("demo.top-up.10"), event -> topUp(1000));
    private final UnorderedList movementList = new UnorderedList();
    private final Deque<Movement> movements = new ArrayDeque<>();

    private int balance;
    private ActivityRoleType role;
    private Integer product;

    private record Movement(String label, int change) {
    }

    WalletDemo() {
        addClassName("bok-site-wallet-demo");
        setId("wallet-demo");

        Div roles = new Div();
        roles.addClassName("bok-site-choices");
        for (ActivityRoleType type : ActivityRoleType.values()) {
            NativeButton choice = new NativeButton(getTranslation("activity-role." + type.name()),
                    event -> chooseRole(type));
            choice.setId("demo-role-" + type.name());
            choice.addClassName("bok-site-choice");
            roleChoices.put(type, choice);
            roles.add(choice);
        }

        Div products = new Div();
        products.addClassNames("bok-site-choices", "bok-site-products");
        for (int i = 0; i < PRICES.length; i++) {
            int index = i;
            Span name = new Span(productName(i));
            Span price = new Span(euro(PRICES[i]));
            price.addClassName("bok-amount");
            NativeButton choice = new NativeButton("", event -> chooseProduct(index));
            choice.add(name, price);
            choice.setId("demo-product-" + (i + 1));
            choice.addClassName("bok-site-choice");
            productChoices.add(choice);
            products.add(choice);
        }

        confirm.setId("demo-confirm");
        confirm.addThemeVariants(ButtonVariant.PRIMARY);
        confirm.addClickListener(event -> sell());
        message.setId("demo-message");
        message.getElement().setAttribute("role", "status");
        topUpFive.setId("demo-top-up-5");
        topUpTen.setId("demo-top-up-10");
        Div topUps = new Div(topUpFive, topUpTen);
        topUps.addClassName("bok-site-top-ups");

        Span participantLabel = new Span(getTranslation("demo.participant"));
        Span participant = new Span(getTranslation("demo.participant.name"));
        participant.addClassName("bok-site-demo-name");
        Span balanceLabel = new Span(getTranslation("demo.balance"));
        balanceText.setId("demo-balance");
        balanceText.addClassNames("bok-amount", "bok-site-demo-balance");
        balanceText.getElement().setAttribute("aria-live", "polite");
        Div head = new Div(new Div(participantLabel, participant), new Div(balanceLabel, balanceText));
        head.addClassName("bok-site-demo-head");

        Div till = new Div(head, label("demo.role"), roles, label("demo.products"), products,
                label("demo.confirm.title"), confirm, message, label("demo.top-up.title"),
                new Paragraph(getTranslation("demo.top-up.rule")), topUps);
        till.addClassName("bok-site-till");

        movementList.setId("demo-movements");
        Button reset = new Button(getTranslation("demo.reset"), event -> reset());
        reset.setId("demo-reset");
        reset.addThemeVariants(ButtonVariant.TERTIARY);
        Div history = new Div(label("demo.movements"), movementList, reset);
        history.addClassName("bok-site-history");

        add(till, history);
        reset();
    }

    private Span label(String key) {
        Span label = new Span(getTranslation(key));
        label.addClassName("bok-site-demo-label");
        return label;
    }

    private void reset() {
        balance = START_BALANCE;
        role = ActivityRoleType.PRIMARY_SUPERVISOR;
        product = null;
        movements.clear();
        movements.push(new Movement(topUpLabel(ActivityRoleType.PRIMARY_SUPERVISOR), 1000));
        movements.push(new Movement(getTranslation("demo.movement.sale", productName(0).toLowerCase(Platform.LOCALE)),
                -PRICES[0]));
        message.setText("");
        refresh();
    }

    private void chooseRole(ActivityRoleType chosen) {
        role = chosen;
        refresh();
    }

    private void chooseProduct(int index) {
        product = index;
        message.setText("");
        refresh();
    }

    // UC-047 BR-005: every role sells; a sale above the balance changes nothing
    private void sell() {
        if (product == null) {
            return;
        }
        int price = PRICES[product];
        if (price > balance) {
            showMessage(getTranslation("demo.insufficient"), false);
            return;
        }
        balance -= price;
        movements.push(new Movement(getTranslation("demo.movement.sale",
                productName(product).toLowerCase(Platform.LOCALE)), -price));
        product = null;
        showMessage(getTranslation("demo.sold", euro(balance)), true);
        refresh();
    }

    // UC-047 BR-005: a Top-up is made by a Supervisor, the Hoofdleiding or an Assistent, never a Member
    private void topUp(int amount) {
        if (role == ActivityRoleType.MEMBER) {
            return;
        }
        balance += amount;
        movements.push(new Movement(topUpLabel(role), amount));
        message.setText("");
        refresh();
    }

    private void showMessage(String text, boolean success) {
        message.setText(text);
        message.setClassName("bok-site-demo-success", success);
        message.setClassName("bok-site-demo-error", !success);
    }

    private void refresh() {
        balanceText.setText(euro(balance));
        roleChoices.forEach((type, choice) -> mark(choice, type == role));
        for (int i = 0; i < productChoices.size(); i++) {
            mark(productChoices.get(i), product != null && product == i);
        }
        confirm.setEnabled(product != null);
        confirm.setText(product == null ? getTranslation("demo.confirm.none")
                : getTranslation("demo.confirm.sale", productName(product).toLowerCase(Platform.LOCALE),
                        euro(PRICES[product])));
        topUpFive.setEnabled(role != ActivityRoleType.MEMBER);
        topUpTen.setEnabled(role != ActivityRoleType.MEMBER);

        movementList.removeAll();
        movements.stream().limit(MOVEMENTS_SHOWN).forEach(movement -> {
            Span amount = new Span((movement.change() < 0 ? "− " : "+ ") + euro(Math.abs(movement.change())));
            amount.addClassNames("bok-amount", movement.change() < 0 ? "bok-site-out" : "bok-site-in");
            movementList.add(new ListItem(new Span(movement.label()), amount));
        });
    }

    private static void mark(NativeButton choice, boolean chosen) {
        choice.setClassName("bok-site-chosen", chosen);
        choice.getElement().setAttribute("aria-pressed", String.valueOf(chosen));
    }

    private String productName(int index) {
        return getTranslation("demo.product." + (index + 1));
    }

    private String topUpLabel(ActivityRoleType by) {
        return getTranslation("demo.movement.top-up." + by.name());
    }

    static String euro(int cents) {
        return String.format(Platform.LOCALE, "€ %d,%02d", cents / 100, cents % 100);
    }
}
