package dev.casteels.baropkamp;

/**
 * A command was well-formed but a business rule of the specification does not allow it.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
