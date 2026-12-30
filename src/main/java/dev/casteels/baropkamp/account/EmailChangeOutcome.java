package dev.casteels.baropkamp.account;

/**
 * UC-048 A10 step 4 and A12: what opening the confirmation link of a new email address did.
 */
public sealed interface EmailChangeOutcome {

    /** A10 step 4: the email address changed; the sign-in carries the new address. */
    record Changed(SignedInStaffUser staffUser) implements EmailChangeOutcome {
    }

    /** A12: the email address stays, for this reason (BR-005). */
    record Refused(Reason reason) implements EmailChangeOutcome {
    }

    /** Why the link changes nothing (A12). */
    enum Reason {
        /** A later email change request replaced it, or no request has the link. */
        REPLACED,
        /** Opened a second time. */
        USED,
        /** Opened 24 hours or later after its email was sent. */
        EXPIRED,
        /** Opened while signed in with another User Account. */
        OTHER_USER_ACCOUNT,
        /** Another User Account took the address in the meantime (UC-009 BR-001). */
        ADDRESS_TAKEN
    }
}
