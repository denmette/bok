package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-051 A1: a Platform Host never resets the Second Factor of their own User Account (BR-001).
 */
public class OwnSecondFactorException extends BusinessRuleException {

    public OwnSecondFactorException() {
        super("A Platform Host never resets their own Second Factor");
    }
}
