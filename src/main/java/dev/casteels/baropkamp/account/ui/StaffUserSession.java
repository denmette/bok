package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.VaadinServletResponse;
import com.vaadin.flow.server.VaadinSession;
import dev.casteels.baropkamp.account.SignedInStaffUser;
import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

/**
 * The session of a signed-in Staff User: the Spring Security context and the Selected Activity.
 */
public final class StaffUserSession {

    private static final String SELECTED_ACTIVITY = StaffUserSession.class.getName() + ".selectedActivity";
    private static final String STAFF_USER = StaffUserSession.class.getName() + ".staffUser";
    private static final String ACTIVITIES_TO_CHOOSE = StaffUserSession.class.getName() + ".activitiesToChoose";

    private StaffUserSession() {
    }

    /**
     * UC-011 step 7: signs the Staff User in. The principal name is the email address of the User Account.
     */
    public static void signIn(SignedInStaffUser staffUser) {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_STAFF_USER"));
        if (staffUser.platformHost()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_PLATFORM_HOST"));
        }
        var authentication = UsernamePasswordAuthenticationToken.authenticated(staffUser.email(), null,
                authorities);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        VaadinSession.getCurrent().setAttribute(STAFF_USER, staffUser);
        VaadinServletRequest request = VaadinServletRequest.getCurrent();
        VaadinServletResponse response = VaadinServletResponse.getCurrent();
        if (request != null && response != null) {
            // a new session id at sign-in, so that an id known before sign-in is of no use
            if (request.getHttpServletRequest().getSession(false) != null) {
                request.getHttpServletRequest().changeSessionId();
            }
            new HttpSessionSecurityContextRepository().saveContext(context, request.getHttpServletRequest(),
                    response.getHttpServletResponse());
        }
    }

    public static Optional<SignedInStaffUser> staffUser() {
        return Optional.ofNullable((SignedInStaffUser) VaadinSession.getCurrent().getAttribute(STAFF_USER));
    }

    public static void select(ActivityOfStaffUser activity) {
        VaadinSession.getCurrent().setAttribute(SELECTED_ACTIVITY, activity);
        VaadinSession.getCurrent().setAttribute(ACTIVITIES_TO_CHOOSE, null);
    }

    public static void askToChoose(List<ActivityOfStaffUser> activities) {
        VaadinSession.getCurrent().setAttribute(SELECTED_ACTIVITY, null);
        VaadinSession.getCurrent().setAttribute(ACTIVITIES_TO_CHOOSE, List.copyOf(activities));
    }

    public static Optional<ActivityOfStaffUser> selectedActivity() {
        return Optional.ofNullable((ActivityOfStaffUser) VaadinSession.getCurrent().getAttribute(SELECTED_ACTIVITY));
    }

    @SuppressWarnings("unchecked")
    public static List<ActivityOfStaffUser> activitiesToChoose() {
        Object activities = VaadinSession.getCurrent().getAttribute(ACTIVITIES_TO_CHOOSE);
        return activities == null ? List.of() : (List<ActivityOfStaffUser>) activities;
    }
}
