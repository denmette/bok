package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import java.util.List;
import java.util.Optional;

/**
 * The outcome of a password sign-in.
 */
public sealed interface SignInOutcome {

    /** A3: the password or the second factor is wrong, or the address has no active User Account with one. */
    record Failed() implements SignInOutcome {
    }

    /** A7: password sign-in for the email address is blocked. */
    record Blocked() implements SignInOutcome {
    }

    /**
     * The Staff User is signed in.
     * @param selectedActivity the Selected Activity of BR-004; empty for A6 and A9
     * @param activitiesToChoose the Activities of A9; empty otherwise
     * @param deviceIdentifier the identifier to store in the browser for another year (BR-006)
     */
    record SignedIn(SignedInStaffUser staffUser, Optional<ActivityOfStaffUser> selectedActivity,
            List<ActivityOfStaffUser> activitiesToChoose, String deviceIdentifier) implements SignInOutcome {
    }
}
