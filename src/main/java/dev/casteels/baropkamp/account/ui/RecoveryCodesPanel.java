package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.server.streams.DownloadHandler;
import com.vaadin.flow.server.streams.DownloadResponse;
import dev.casteels.baropkamp.ui.Bok;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * UC-046 BR-004: the Recovery Codes, shown once with the choices "Kopiëren" and "Downloaden", until the Staff User
 * chooses "Ik heb mijn herstelcodes bewaard" (UC-046 step 5, UC-010 step 8, UC-048 A3, A15, A17).
 */
final class RecoveryCodesPanel {

    private RecoveryCodesPanel() {
    }

    /** The content of the panel; the caller puts it in a card, or in the card it shows already. */
    static Div create(List<String> codes, Runnable saved) {
        Div list = new Div();
        list.setId("recovery-codes");
        list.addClassName("bok-recovery-codes");
        codes.forEach(code -> list.add(new Span(code)));
        String text = String.join("\n", codes) + "\n";
        Button copy = new Button(list.getTranslation("recovery-codes.copy"));
        // copied in the browser itself, within the click that allows it
        copy.getElement().executeJs("this.addEventListener('click', () => navigator.clipboard.writeText($0))",
                text);
        String fileName = list.getTranslation("recovery-codes.file-name");
        Anchor download = new Anchor(DownloadHandler.fromInputStream(event -> {
            byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
            return new DownloadResponse(new ByteArrayInputStream(bytes),
                    fileName, "text/plain;charset=UTF-8", bytes.length);
        }), "");
        download.add(new Button(list.getTranslation("recovery-codes.download")));
        download.setDownload(true);
        download.setId("recovery-codes-download");
        Button done = new Button(list.getTranslation("recovery-codes.saved"), click -> saved.run());
        done.addThemeVariants(ButtonVariant.PRIMARY);
        Paragraph instruction = new Paragraph(list.getTranslation("recovery-codes.instruction"));
        instruction.setId("recovery-codes-instruction");
        Div actions = Bok.actions(copy, download, done);
        actions.addClassName("bok-start");
        Div panel = new Div(new H2(list.getTranslation("recovery-codes.title")), instruction, list, actions);
        panel.setId("recovery-codes-panel");
        return panel;
    }
}
