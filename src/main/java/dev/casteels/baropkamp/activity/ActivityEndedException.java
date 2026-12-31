package dev.casteels.baropkamp.activity;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-005 A4, OQ-240
 */
public class ActivityEndedException extends BusinessRuleException {

    public ActivityEndedException() {
        super(" the Activity ended, so its settings cannot be changed (BR-006).:The Activity has ended");
    }
}
