package dev.casteels.baropkamp.account.ui;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import dev.casteels.baropkamp.account.SecondFactor;
import dev.casteels.baropkamp.account.SecondFactorService;
import dev.casteels.baropkamp.account.SignedInStaffUser;
import dev.casteels.baropkamp.account.WrongVerificationCodeException;
import dev.casteels.baropkamp.ui.Bok;
import jakarta.annotation.security.PermitAll;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * UC-046 Set Up Second Factor.
 */
@Route(value = "second-factor", layout = MainLayout.class)
@PermitAll
public class SetUpSecondFactorView extends VerticalLayout implements HasDynamicTitle, BeforeEnterObserver {

    private final SecondFactorService secondFactorService;
    private final TextField code = CodeFields.verificationCode();
    private String secret;

    public SetUpSecondFactorView(SecondFactorService secondFactorService) {
        this.secondFactorService = secondFactorService;
        setPadding(false);
        setSpacing(false);
        addClassName("bok-page");
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        SignedInStaffUser staffUser = StaffUserSession.staffUser().orElseThrow();
        // UC-046 precondition: a password sign-in method without a Second Factor
        if (!secondFactorService.canSetUp(staffUser.userAccountId())) {
            // UC-011 A13: a Second Factor that exists already lifts the requirement
            StaffUserSession.secondFactorSetUp();
            event.forwardTo(DashboardView.class);
            return;
        }
        // UC-046 step 1
        secret = secondFactorService.newSecret();
        removeAll();
        Paragraph instruction = new Paragraph(getTranslation("second-factor.instruction"));
        instruction.addClassName("bok-lead");
        boolean required = StaffUserSession.secondFactorRequired();
        Image qrCode = new Image(qrCode(SecondFactor.keyUri(secret, staffUser.email())),
                getTranslation("second-factor.qr-code"));
        qrCode.setId("second-factor-qr-code");

        // UC-046 step 2: the secret as text to type, in groups of four
        Span secretText = new Span(secret.replaceAll("(.{4})(?!$)", "$1 "));
        secretText.setId("second-factor-secret");
        secretText.addClassName("bok-secret");
        Paragraph help = new Paragraph(getTranslation("second-factor.help"));
        help.addClassName("bok-help");
        code.clear();
        code.setInvalid(false);
        Button enable = new Button(getTranslation("second-factor.enable"), click -> enable(staffUser));
        enable.addThemeVariants(ButtonVariant.PRIMARY);
        // UC-046 A2: nothing is stored, and the secret is forgotten
        Button later = new Button(getTranslation("second-factor.later"), click -> {
            secret = null;
            UI.getCurrent().navigate(DashboardView.class);
        });
        Div secretColumn = new Div(secretText, help);
        secretColumn.addClassName("bok-setup-secret");
        Div setup = new Div(qrCode, secretColumn);
        setup.addClassName("bok-setup");
        code.setWidth("16em");
        // UC-011 A13: a Platform Host gets no choice "Later" (BR-001)
        Div actions = required ? Bok.actions(enable) : Bok.actions(enable, later);
        actions.addClassName("bok-start");
        Div card = Bok.card(setup, CodeFields.hiddenUsername(staffUser.email()), code, actions);
        card.getStyle().set("max-width", "720px");
        Div head = new Div(new H1(getTranslation("second-factor.set-up-title")));
        if (required) {
            // UC-011 A13 step 1
            Paragraph mustSetUp = new Paragraph(getTranslation("second-factor.platform-host-required"));
            mustSetUp.setId("second-factor-required");
            head.add(Bok.alert(Bok.Alert.WARNING, mustSetUp));
        }
        head.add(instruction);
        head.addClassName("bok-page-head");
        add(head, card);
    }

    private void enable(SignedInStaffUser staffUser) {
        List<String> recoveryCodes;
        try {
            recoveryCodes = secondFactorService.setUp(staffUser.userAccountId(), secret, code.getValue());
        }
        catch (WrongVerificationCodeException ex) {
            // UC-046 A1: nothing stored, the same secret stays
            code.setInvalid(true);
            code.setErrorMessage(getTranslation("second-factor.wrong-code"));
            return;
        }
        secret = null;
        // UC-011 A13 step 3: with the Second Factor set up, the Platform Host access follows
        StaffUserSession.secondFactorSetUp();
        Notification notification = Notification.show(getTranslation("second-factor.enabled"));
        notification.addThemeVariants(NotificationVariant.SUCCESS);
        // UC-046 step 5: the Recovery Codes once (BR-004), then back to where the setup started; the dashboard
        // shows A6 or A9 when the sign-in reached them
        removeAll();
        add(Bok.card(RecoveryCodesPanel.create(recoveryCodes, () -> UI.getCurrent().navigate(DashboardView.class))));
    }

    static String qrCode(String content) {
        try {
            BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0,
                    Map.of(EncodeHintType.MARGIN, 4, EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M));
            StringBuilder path = new StringBuilder();
            for (int y = 0; y < matrix.getHeight(); y++) {
                for (int x = 0; x < matrix.getWidth(); x++) {
                    if (matrix.get(x, y)) {
                        path.append('M').append(x).append(' ').append(y).append("h1v1h-1z");
                    }
                }
            }
            String svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 " + matrix.getWidth() + " "
                    + matrix.getHeight() + "\" shape-rendering=\"crispEdges\"><rect width=\"100%\" height=\"100%\" "
                    + "fill=\"#fff\"/><path fill=\"#000\" d=\"" + path + "\"/></svg>";
            return "data:image/svg+xml;base64," + Base64.getEncoder().encodeToString(
                    svg.getBytes(StandardCharsets.UTF_8));
        }
        catch (WriterException ex) {
            throw new IllegalStateException("The code to scan could not be made", ex);
        }
    }

    @Override
    public String getPageTitle() {
        return getTranslation("second-factor.set-up-title");
    }
}
