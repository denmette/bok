package dev.casteels.baropkamp.activity;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-005 A3
 */
public class InvalidTimeZoneException extends BusinessRuleException {

    public InvalidTimeZoneException() {
        super(" the time zone is not an IANA time zone name of at most 50 characters.:Not an IANA time zone");
    }
}
