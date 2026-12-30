package dev.casteels.baropkamp.account;

/**
 * What an Invitation link opens (UC-010 step 2).
 */
public sealed interface OpenedInvitation {

    /**
     * Step 2: the Invitation is valid; its User Account is shown with its name and email address.
     * @param secondFactorRequired whether a password needs a Second Factor, without "Later" (A2, BR-002)
     */
    record Valid(String name, String email, boolean secondFactorRequired) implements OpenedInvitation {
    }

    /** A3: expired, used or replaced by a newer Invitation; A6: the link matches no Invitation. */
    record NoLongerValid() implements OpenedInvitation {
    }

    /** A5: the User Account of the Invitation is disabled. */
    record Disabled() implements OpenedInvitation {
    }
}
