package dev.casteels.baropkamp.account;

import java.util.Arrays;

/**
 * State of a User Account, stored with the value the entity model names.
 */
public enum UserAccountStatus {

    INVITED("Invited"),
    ACTIVE("Active"),
    DISABLED("Disabled"),
    DELETED("Deleted");

    private final String value;

    UserAccountStatus(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static UserAccountStatus of(String value) {
        return Arrays.stream(values())
                .filter(status -> status.value.equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown User Account status: " + value));
    }
}
