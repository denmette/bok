package dev.casteels.baropkamp.account;

import java.util.List;

/**
 * Names the browser and operating system of a sign-in from what the browser reports (UC-011 BR-007).
 */
final class DeviceDescription {

    private record Name(List<String> reported, String name) {
    }

    // UC-011 BR-007: The first row that matches, from top to bottom, gives the browser name.
    private static final List<Name> BROWSERS = List.of(
            new Name(List.of("Edg/", "EdgA/", "EdgiOS/"), "Edge"),
            new Name(List.of("OPR/", "SamsungBrowser/"), "onbekende browser"),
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

    static String of(String userAgent) {
        String reported = userAgent == null ? "" : userAgent;
        return name(BROWSERS, reported, "onbekende browser") + " op "
                + name(SYSTEMS, reported, "onbekend besturingssysteem");
    }

    private static String name(List<Name> names, String reported, String unknown) {
        return names.stream()
                .filter(name -> name.reported().stream().anyMatch(reported::contains))
                .map(Name::name)
                .findFirst()
                .orElse(unknown);
    }
}
