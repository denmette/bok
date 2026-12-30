package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-049 A2: a disabled or deleted User Account cannot receive the Platform Host role (BR-001).
 */
public class NotEligibleForPlatformHostException extends BusinessRuleException {

    public NotEligibleForPlatformHostException() {
        super("The User Account is disabled or deleted");
    }
}
