package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-048 A1, A11: password sign-in for the email address of the User Account is blocked (UC-011 BR-002), so no
 * password or code was checked.
 */
public class PasswordSignInBlockedException extends BusinessRuleException {

    public PasswordSignInBlockedException() {
        super("Password sign-in for the email address is blocked");
    }
}
