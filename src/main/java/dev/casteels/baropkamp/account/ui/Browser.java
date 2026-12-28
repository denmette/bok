package dev.casteels.baropkamp.account.ui;

import java.util.Optional;

/**
 * The browser a Staff User signs in from: the identifier it holds for known devices (UC-011 BR-006) and what
 * it reports about itself (BR-007).
 */
public interface Browser {

    Optional<String> deviceIdentifier();

    String userAgent();

    /** Stores the device identifier in the browser for one year. */
    void storeDeviceIdentifier(String identifier);
}
