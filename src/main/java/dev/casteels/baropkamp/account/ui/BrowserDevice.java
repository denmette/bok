package dev.casteels.baropkamp.account.ui;

import java.util.Optional;

/**
 * UC-011 BR-006, BR-007: the device a Staff User signs in from, by the identifier its browser keeps and what it
 * reports about itself.
 */
public interface BrowserDevice {

    Optional<String> deviceIdentifier();

    String userAgent();

    /** Stores the device identifier in the browser for one year. */
    void storeDeviceIdentifier(String identifier);
}
