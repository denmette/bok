package dev.casteels.baropkamp.account;

/**
 * UC-004 BR-003: the remaining access of the current Primary Supervisor is chosen explicitly, never by default.
 */
public class ReplacementChoiceRequiredException extends RuntimeException {

    public ReplacementChoiceRequiredException() {
        super("The remaining access of the current Primary Supervisor is not chosen");
    }
}
