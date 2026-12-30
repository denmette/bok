package dev.casteels.baropkamp.account;

/**
 * What an Invitation link opens (UC-010 step 2).
 */
public sealed interface OpenedInvitation {

    /** Step 2: the Invitation is valid; its User Account is shown with its name and email address. */
    record Valid(String name, String email) implements OpenedInvitation {
    }

    /** A3: expired, used or replaced by a newer Invitation; A6: the link matches no Invitation. */
    record NoLongerValid() implements OpenedInvitation {
    }

    /** A5: the User Account of the Invitation is disabled. */
    record Disabled() implements OpenedInvitation {
    }
}
