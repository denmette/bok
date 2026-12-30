package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import java.util.List;
import java.util.Optional;

/**
 * The outcome of a sign-in with a password or a Passkey.
 */
public sealed interface SignInOutcome {

    /**
     * A3: the password or the code is wrong, or the address has no active User Account with a password; A4: no
     * active User Account is linked to the Passkey.
     */
    record Failed() implements SignInOutcome {
    }

    /** A7: password sign-in for the email address is blocked. */
    record Blocked() implements SignInOutcome {
    }

    /** A8: the Passkey did not confirm the sign-in; nothing is recorded. */
    record NotConfirmed() implements SignInOutcome {
    }

    /** A2 step 3: the password is right, and the code of the Second Factor is asked for. */
    record SecondFactorRequired(PendingSecondFactor pending) implements SignInOutcome {
    }

    /**
     * The Staff User is signed in.
     * @param selectedActivity the Selected Activity of BR-004; empty for A6 and A9
     * @param activitiesToChoose the Activities of A9; empty otherwise
     * @param deviceIdentifier the identifier to store in the browser for another year (BR-006)
     * @param secondFactorReminder whether the reminder of A12 follows: a password sign-in without Second Factor
     */
    record SignedIn(SignedInStaffUser staffUser, Optional<ActivityOfStaffUser> selectedActivity,
            List<ActivityOfStaffUser> activitiesToChoose, String deviceIdentifier, boolean secondFactorReminder)
            implements SignInOutcome {
    }
}
