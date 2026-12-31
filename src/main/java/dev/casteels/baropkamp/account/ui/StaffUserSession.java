package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.VaadinServletResponse;
import com.vaadin.flow.server.VaadinSession;
import dev.casteels.baropkamp.account.SignedInStaffUser;
import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.activity.ActivityRoleType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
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
    private static final String SECOND_FACTOR_REQUIRED = StaffUserSession.class.getName() + ".secondFactorRequired";
    private static final GrantedAuthority SUPERVISOR = new SimpleGrantedAuthority("ROLE_SUPERVISOR");

    private StaffUserSession() {
    }

    /**
     * UC-011 step 7: signs the Staff User in. The principal name is the email address of the User Account.
     */
    public static void signIn(SignedInStaffUser staffUser) {
        signIn(staffUser, false);
    }

    /**
     * UC-011 A13: signs a Platform Host in who must set up a Second Factor first; until {@link #secondFactorSetUp}
     * the session has no Platform Host access and {@link MainLayout} shows only the setup.
     */
    public static void signInUntilSecondFactor(SignedInStaffUser staffUser) {
        signIn(staffUser, true);
    }

    /** UC-011 A13 step 3: the Second Factor is set up, and the Platform Host access follows. */
    public static void secondFactorSetUp() {
        staffUser().filter(staffUser -> secondFactorRequired()).ifPresent(StaffUserSession::signIn);
    }

    public static boolean secondFactorRequired() {
        return Boolean.TRUE.equals(VaadinSession.getCurrent().getAttribute(SECOND_FACTOR_REQUIRED));
    }

    private static void signIn(SignedInStaffUser staffUser, boolean secondFactorRequired) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_STAFF_USER"));
        // UC-049 BR-002: the role as it was at this sign-in; a later grant gives access from the next one
        // UC-011 BR-001: no Platform Host access before the Second Factor is set up (A13)
        if (staffUser.platformHost() && !secondFactorRequired) {
            authorities.add(new SimpleGrantedAuthority("ROLE_PLATFORM_HOST"));
        }
        // the Supervisor role of the Selected Activity stays when the sign-in is renewed (UC-011 A13 step 3)
        if (selectedActivity().filter(StaffUserSession::supervisor).isPresent()) {
            authorities.add(SUPERVISOR);
        }
        var authentication = UsernamePasswordAuthenticationToken.authenticated(staffUser.email(), null,
                authorities);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        VaadinSession.getCurrent().setAttribute(STAFF_USER, staffUser);
        VaadinSession.getCurrent().setAttribute(SECOND_FACTOR_REQUIRED, secondFactorRequired ? Boolean.TRUE : null);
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

    /**
     * UC-048 A9, A10 step 4: the same sign-in with the name and email address the User Account has now; the
     * principal name follows the new email address, the access stays as it was.
     */
    public static void changed(SignedInStaffUser staffUser) {
        VaadinSession.getCurrent().setAttribute(STAFF_USER, staffUser);
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        if (current == null) {
            return;
        }
        save(UsernamePasswordAuthenticationToken.authenticated(staffUser.email(), null, current.getAuthorities()));
    }

    public static Optional<SignedInStaffUser> staffUser() {
        return Optional.ofNullable((SignedInStaffUser) VaadinSession.getCurrent().getAttribute(STAFF_USER));
    }

    public static void select(ActivityOfStaffUser activity) {
        VaadinSession.getCurrent().setAttribute(SELECTED_ACTIVITY, activity);
        VaadinSession.getCurrent().setAttribute(ACTIVITIES_TO_CHOOSE, null);
        withSupervisorRole(supervisor(activity));
    }

    public static void askToChoose(List<ActivityOfStaffUser> activities) {
        VaadinSession.getCurrent().setAttribute(SELECTED_ACTIVITY, null);
        VaadinSession.getCurrent().setAttribute(ACTIVITIES_TO_CHOOSE, List.copyOf(activities));
        withSupervisorRole(false);
    }

    private static boolean supervisor(ActivityOfStaffUser activity) {
        return activity.role() == ActivityRoleType.PRIMARY_SUPERVISOR
                || activity.role() == ActivityRoleType.ASSISTANT_SUPERVISOR;
    }

    /**
     * UC-016 BR-001: the role in the Selected Activity decides the permissions; a Supervisor of it opens the
     * Supervisor screens (ROLE_SUPERVISOR), the services check the role again in the database (NFR-015).
     */
    private static void withSupervisorRole(boolean supervisor) {
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        if (current == null) {
            return;
        }
        List<GrantedAuthority> authorities = new ArrayList<>(current.getAuthorities());
        authorities.remove(SUPERVISOR);
        if (supervisor) {
            authorities.add(SUPERVISOR);
        }
        save(UsernamePasswordAuthenticationToken.authenticated(current.getName(), null, authorities));
    }

    private static void save(Authentication authentication) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        VaadinServletRequest request = VaadinServletRequest.getCurrent();
        VaadinServletResponse response = VaadinServletResponse.getCurrent();
        if (request != null && response != null) {
            new HttpSessionSecurityContextRepository().saveContext(context, request.getHttpServletRequest(),
                    response.getHttpServletResponse());
        }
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
