package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import jakarta.servlet.http.Cookie;
import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * The browser of the current request, with the device identifier in a cookie of one year and the sign-in in a
 * cookie of the browser session.
 */
@Component
class VaadinBrowser implements BrowserDevice, SignInMarker {

    static final String COOKIE = "bok-device";
    static final String SIGNED_IN_COOKIE = "bok-signed-in";

    @Override
    public Optional<String> deviceIdentifier() {
        return cookie(COOKIE);
    }

    private static Optional<String> cookie(String name) {
        Cookie[] cookies = VaadinRequest.getCurrent().getCookies();
        return cookies == null ? Optional.empty() : Arrays.stream(cookies)
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }

    @Override
    public boolean signedInHere() {
        return cookie(SIGNED_IN_COOKIE).isPresent();
    }

    @Override
    public void markSignedIn() {
        // a cookie of the browser session: closing the browser forgets it
        VaadinResponse.getCurrent().addCookie(cookie(SIGNED_IN_COOKIE, "1", -1));
    }

    @Override
    public void forgetSignedIn() {
        VaadinResponse.getCurrent().addCookie(cookie(SIGNED_IN_COOKIE, "", 0));
    }

    private static Cookie cookie(String name, String value, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setMaxAge(maxAge);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(VaadinRequest.getCurrent().isSecure());
        cookie.setAttribute("SameSite", "Lax");
        return cookie;
    }

    @Override
    public String userAgent() {
        return VaadinRequest.getCurrent().getHeader("User-Agent");
    }

    @Override
    public void storeDeviceIdentifier(String identifier) {
        // UC-011 BR-006: The identifier is stored in the browser for one year.
        VaadinResponse.getCurrent().addCookie(cookie(COOKIE, identifier, (int) Duration.ofDays(365).toSeconds()));
    }
}
