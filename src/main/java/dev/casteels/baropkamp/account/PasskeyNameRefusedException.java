package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-048 BR-007: the name of a Passkey is empty or longer than 50 characters; nothing is stored.
 */
public class PasskeyNameRefusedException extends BusinessRuleException {

    private final boolean empty;

    PasskeyNameRefusedException(boolean empty) {
        super(empty ? "The name of the Passkey is empty" : "The name of the Passkey is longer than 50 characters");
        this.empty = empty;
    }

    /** Whether the name is empty; otherwise it is too long. */
    public boolean empty() {
        return empty;
    }

    // UC-048 BR-007: The name is trimmed of spaces at the start and end and has 1 to 50 characters.
    static String check(String name) {
        String trimmed = name == null ? "" : name.strip();
        if (trimmed.isEmpty() || trimmed.length() > 50) {
            throw new PasskeyNameRefusedException(trimmed.isEmpty());
        }
        return trimmed;
    }
}
