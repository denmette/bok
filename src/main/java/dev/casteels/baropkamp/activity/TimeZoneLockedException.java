package dev.casteels.baropkamp.activity;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-005 A1: the time zone is changed while the Activity is in status Active (BR-005).
 */
public class TimeZoneLockedException extends BusinessRuleException {

    public TimeZoneLockedException() {
        super("The time zone can be changed in status Preparation only");
    }
}
