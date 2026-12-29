package dev.casteels.baropkamp;

import com.vaadin.flow.i18n.DefaultI18NProvider;
import com.vaadin.flow.i18n.I18NProvider;
import java.util.List;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The language of the operational application (C-012): Dutch only for now (OQ-134). Every text is in
 * vaadin-i18n/translations.properties; adding translations_en.properties and its locale here offers
 * English without other code changes.
 */
@Configuration(proxyBeanMethods = false)
class LocalizationConfiguration {

    static final Locale DUTCH = Locale.of("nl");

    // UC-036 BR-002: every text of the platform, the Privacy Information included, is Dutch
    @Bean
    I18NProvider i18nProvider() {
        return new DefaultI18NProvider(List.of(DUTCH));
    }
}
