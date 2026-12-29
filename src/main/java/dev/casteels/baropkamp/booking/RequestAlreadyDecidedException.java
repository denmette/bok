package dev.casteels.baropkamp.booking;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-002 BR-003: the request is no longer pending, because it was decided already.
 */
public class RequestAlreadyDecidedException extends BusinessRuleException {

    public RequestAlreadyDecidedException(long requestId) {
        super("The Activity Registration Request " + requestId + " is decided already");
    }
}
