package dev.casteels.baropkamp.activity;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-005 A4, A5: the Activity ended, so its settings cannot be changed (BR-006).
 */
public class ActivityEndedException extends BusinessRuleException {

    public ActivityEndedException() {
        super("The Activity has ended");
    }
}
