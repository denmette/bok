package dev.casteels.baropkamp.activity;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-003 A1: the planned dates break UC-001 BR-002.
 */
public class InvalidActivityDatesException extends BusinessRuleException {

    public InvalidActivityDatesException(String message) {
        super(message);
    }
}
