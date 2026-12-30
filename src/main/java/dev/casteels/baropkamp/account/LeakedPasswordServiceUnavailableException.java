package dev.casteels.baropkamp.account;

/**
 * NFR-026: the Leaked Password Service gave no answer within 2 seconds; the check is skipped.
 */
public class LeakedPasswordServiceUnavailableException extends RuntimeException {

    public LeakedPasswordServiceUnavailableException(Throwable cause) {
        super("The Leaked Password Service gave no answer", cause);
    }
}
