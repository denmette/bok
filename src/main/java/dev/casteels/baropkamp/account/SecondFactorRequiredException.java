package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-010 BR-002: a password of a User Account granted the Platform Host role while invited needs a Second Factor.
 */
public class SecondFactorRequiredException extends BusinessRuleException {

    public SecondFactorRequiredException() {
        super("A Platform Host completes a password only with a Second Factor");
    }
}
