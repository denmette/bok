package dev.casteels.baropkamp.booking;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-001 BR-002: the planned start date lies before today, or the planned end date before the start date.
 */
public class InvalidPlannedDatesException extends BusinessRuleException {

    public InvalidPlannedDatesException(String message) {
        super(message);
    }
}
