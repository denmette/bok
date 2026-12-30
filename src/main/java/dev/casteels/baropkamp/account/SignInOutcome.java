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
     * @param withoutSecondFactor a password sign-in whose password sign-in method has no Second Factor
     */
    record SignedIn(SignedInStaffUser staffUser, Optional<ActivityOfStaffUser> selectedActivity,
            List<ActivityOfStaffUser> activitiesToChoose, String deviceIdentifier, boolean withoutSecondFactor)
            implements SignInOutcome {

        /** A12: the reminder follows, for a User Account without the Platform Host role. */
        public boolean secondFactorReminder() {
            return withoutSecondFactor && !staffUser.platformHost();
        }

        /** A13: a Platform Host must set up the Second Factor first, without "Later". */
        // UC-011 BR-001: A Platform Host without a Second Factor must set one up before continuing.
        public boolean secondFactorRequired() {
            return withoutSecondFactor && staffUser.platformHost();
        }
    }
}
