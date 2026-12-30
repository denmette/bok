package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-048 A2, A14 step 3, UC-010 A2 step 1: the new password is refused, for the reason the new password is marked with.
 */
public class NewPasswordRefusedException extends BusinessRuleException {

    /** Why the new password is refused. */
    public enum Reason {
        /** The two entries of the new password differ. */
        ENTRIES_DIFFER,
        /** BR-004: fewer than 12 characters. */
        TOO_SHORT,
        /** BR-004: the same as the current password. */
        SAME_AS_CURRENT,
        /** BR-004: known from a data leak (NFR-026). */
        LEAKED
    }

    private final Reason reason;

    public NewPasswordRefusedException(Reason reason) {
        super("The new password is refused: " + reason);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
