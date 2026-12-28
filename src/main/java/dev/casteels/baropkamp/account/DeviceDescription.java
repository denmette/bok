package dev.casteels.baropkamp.account;

import java.util.List;
import java.util.Optional;

/**
 * Names the browser and operating system of a sign-in from what the browser reports (UC-011 BR-007).
 */
final class DeviceDescription {

    /** A row whose name is empty means the browser is named as unknown. */
    private record Name(List<String> reported, Optional<String> name) {

        Name(List<String> reported, String name) {
            this(reported, Optional.ofNullable(name));
        }
    }

    // UC-011 BR-007: The first row that matches, from top to bottom, gives the browser name.
    private static final List<Name> BROWSERS = List.of(
            new Name(List.of("Edg/", "EdgA/", "EdgiOS/"), "Edge"),
            new Name(List.of("OPR/", "SamsungBrowser/"), (String) null),
            new Name(List.of("Chrome/", "CriOS/"), "Chrome"),
            new Name(List.of("Firefox/", "FxiOS/"), "Firefox"),
            new Name(List.of("Safari/"), "Safari"));

    // UC-011 BR-007: The first row that matches gives the operating system name.
    private static final List<Name> SYSTEMS = List.of(
            new Name(List.of("iPhone"), "iOS"),
            new Name(List.of("iPad"), "iPadOS"),
            new Name(List.of("Android"), "Android"),
            new Name(List.of("Windows"), "Windows"),
            new Name(List.of("Macintosh"), "macOS"),
            new Name(List.of("Linux"), "Linux"));

    private DeviceDescription() {
    }

    /** The browser name, or empty for an unknown browser. */
    static Optional<String> browser(String userAgent) {
        return name(BROWSERS, userAgent);
    }

    /** The operating system name, or empty for an unknown operating system. */
    static Optional<String> system(String userAgent) {
        return name(SYSTEMS, userAgent);
    }

    private static Optional<String> name(List<Name> names, String userAgent) {
        String reported = userAgent == null ? "" : userAgent;
        return names.stream()
                .filter(name -> name.reported().stream().anyMatch(reported::contains))
                .findFirst()
                .flatMap(Name::name);
    }
}
