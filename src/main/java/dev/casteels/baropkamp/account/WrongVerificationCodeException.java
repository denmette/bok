package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-046 A1: the entered code does not belong to the secret at that moment.
 */
public class WrongVerificationCodeException extends BusinessRuleException {

    public WrongVerificationCodeException() {
        super("The verification code does not belong to the secret");
    }
}
