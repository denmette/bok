package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-048 A8 step 1, BR-001: the Passkey is the last sign-in method of the User Account.
 */
public class LastSignInMethodException extends BusinessRuleException {

    public LastSignInMethodException() {
        super("The last sign-in method of a User Account cannot be removed");
    }
}
