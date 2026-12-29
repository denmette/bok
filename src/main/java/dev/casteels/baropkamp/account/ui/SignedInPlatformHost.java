package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.spring.security.AuthenticationContext;
import dev.casteels.baropkamp.account.UserAccountService;
import org.springframework.stereotype.Component;

/**
 * The User Account of the Platform Host signed in on the current request, for the actions it is recorded on.
 */
@Component
public class SignedInPlatformHost {

    private final AuthenticationContext authenticationContext;
    private final UserAccountService userAccountService;

    SignedInPlatformHost(AuthenticationContext authenticationContext, UserAccountService userAccountService) {
        this.authenticationContext = authenticationContext;
        this.userAccountService = userAccountService;
    }

    public long id() {
        // the principal name is the email address of the Staff User (StaffUserSession.signIn)
        String principal = authenticationContext.getPrincipalName()
                .orElseThrow(() -> new IllegalStateException("No signed-in Platform Host"));
        return userAccountService.findByEmail(principal)
                .orElseThrow(() -> new IllegalStateException("No User Account for the signed-in Platform Host"))
                .id();
    }
}
