package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-051 A2: the User Account has no password sign-in method with a Second Factor.
 */
public class NoSecondFactorException extends BusinessRuleException {

    private final String name;

    public NoSecondFactorException(String name) {
        super("The User Account has no Second Factor");
        this.name = name;
    }

    public String name() {
        return name;
    }
}
