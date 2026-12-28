package dev.casteels.baropkamp;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.aura.Aura;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of Bar op Kamp. Loads the Aura theme and the application styles of the design system.
 */
@SpringBootApplication
@StyleSheet(Aura.STYLESHEET)
@StyleSheet("styles.css")
public class BarOpKampApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(BarOpKampApplication.class, args);
    }
}
