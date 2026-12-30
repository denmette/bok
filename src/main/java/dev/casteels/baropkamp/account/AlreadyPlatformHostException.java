package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-049 A3: the User Account already has the Platform Host role.
 */
public class AlreadyPlatformHostException extends BusinessRuleException {

    private final String name;

    public AlreadyPlatformHostException(String name) {
        super("The User Account already has the Platform Host role");
        this.name = name;
    }

    public String name() {
        return name;
    }
}
