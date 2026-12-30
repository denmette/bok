package dev.casteels.baropkamp.account;

/**
 * UC-010 A4, UC-011 A8: the device did not register or confirm the Passkey, or its answer does not hold.
 */
public class PasskeyNotConfirmedException extends RuntimeException {

    PasskeyNotConfirmedException(Throwable cause) {
        super("The Passkey was not confirmed", cause);
    }
}
