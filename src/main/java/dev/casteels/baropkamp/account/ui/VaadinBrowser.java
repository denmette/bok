package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import jakarta.servlet.http.Cookie;
import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * The browser of the current request, with the device identifier in a cookie of one year.
 */
@Component
class VaadinBrowser implements Browser {

    static final String COOKIE = "bok-device";

    @Override
    public Optional<String> deviceIdentifier() {
        Cookie[] cookies = VaadinRequest.getCurrent().getCookies();
        return cookies == null ? Optional.empty() : Arrays.stream(cookies)
                .filter(cookie -> COOKIE.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }

    @Override
    public String userAgent() {
        return VaadinRequest.getCurrent().getHeader("User-Agent");
    }

    @Override
    public void storeDeviceIdentifier(String identifier) {
        Cookie cookie = new Cookie(COOKIE, identifier);
        // UC-011 BR-006: The identifier is stored in the browser for one year.
        cookie.setMaxAge((int) Duration.ofDays(365).toSeconds());
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(VaadinRequest.getCurrent().isSecure());
        cookie.setAttribute("SameSite", "Lax");
        VaadinResponse.getCurrent().addCookie(cookie);
    }
}
