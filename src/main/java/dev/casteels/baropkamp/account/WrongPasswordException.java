package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-048 A1, A11: the current password that was entered is wrong.
 */
public class WrongPasswordException extends BusinessRuleException {

    public WrongPasswordException() {
        super("The current password is wrong");
    }
}
