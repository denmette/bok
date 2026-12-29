package dev.casteels.baropkamp;

import java.time.ZoneId;
import java.util.Locale;

/**
 * The language and time zone of the whole platform: every screen, email and notification is Dutch (C-012, OQ-134)
 * and every moment is shown in Belgian time.
 */
public final class Platform {

    public static final Locale LOCALE = Locale.of("nl");

    public static final ZoneId ZONE = ZoneId.of("Europe/Brussels");

    private Platform() {
    }
}
