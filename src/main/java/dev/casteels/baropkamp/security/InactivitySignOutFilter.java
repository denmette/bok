package dev.casteels.baropkamp.security;

import com.vaadin.flow.server.HandlerHelper;
import com.vaadin.flow.shared.ApplicationConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * UC-045 A1: ends the session of a Staff User 30 minutes after the last action, before the next request is
 * handled. It runs before Spring Security, so a request that comes too late is handled as one without sign-in.
 */
public class InactivitySignOutFilter extends OncePerRequestFilter {

    static final String LAST_ACTION = InactivitySignOutFilter.class.getName() + ".lastAction";

    private final Clock clock;
    private final Duration timeout;

    public InactivitySignOutFilter(Clock clock, Duration timeout) {
        this.clock = clock;
        this.timeout = timeout;
    }

    /** The same rule with another clock, for checking it with moments of one's own choice. */
    public InactivitySignOutFilter withClock(Clock otherClock) {
        return new InactivitySignOutFilter(otherClock, timeout);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Instant now = clock.instant();
            Instant lastAction = (Instant) session.getAttribute(LAST_ACTION);
            // UC-045 BR-001: an action 30 minutes after the last one or later finds the session ended
            if (lastAction != null && !now.isBefore(lastAction.plus(timeout))) {
                session.invalidate();
            }
            // UC-045 BR-001: what an open screen sends by itself does not count as an action
            else if (lastAction == null || !isHeartbeat(request)) {
                session.setAttribute(LAST_ACTION, now);
            }
        }
        chain.doFilter(request, response);
    }

    private static boolean isHeartbeat(HttpServletRequest request) {
        return HandlerHelper.RequestType.HEARTBEAT.getIdentifier()
                .equals(request.getParameter(ApplicationConstants.REQUEST_TYPE_PARAMETER));
    }
}
