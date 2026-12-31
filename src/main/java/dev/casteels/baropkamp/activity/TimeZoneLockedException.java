package dev.casteels.baropkamp.activity;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-005 A1
 */
public class TimeZoneLockedException extends BusinessRuleException {

    public TimeZoneLockedException() {
        super(" the time zone is changed while the Activity is not in status Preparation (BR-005).:The time zone can be changed in status Preparation only");
    }
}
