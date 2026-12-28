package dev.casteels.baropkamp;

import com.vaadin.flow.i18n.DefaultI18NProvider;
import com.vaadin.flow.i18n.I18NProvider;
import java.util.List;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The languages of the operational application (C-012): English and Dutch. Vaadin shows the
 * one the browser prefers and English when the browser prefers neither (OQ-113).
 */
@Configuration(proxyBeanMethods = false)
class LocalizationConfiguration {

    static final Locale DUTCH = Locale.of("nl");

    @Bean
    I18NProvider i18nProvider() {
        return new DefaultI18NProvider(List.of(Locale.ENGLISH, DUTCH));
    }
}
