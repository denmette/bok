package dev.casteels.baropkamp.activity;

import java.util.Arrays;

/**
 * Role of a User Account in an Activity, stored with the value the entity model names.
 */
public enum ActivityRoleType {

    PRIMARY_SUPERVISOR("Primary Supervisor"),
    ASSISTANT_SUPERVISOR("Assistant Supervisor"),
    MEMBER("Member");

    private final String value;

    ActivityRoleType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static ActivityRoleType of(String value) {
        return Arrays.stream(values()).filter(role -> role.value.equals(value)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown role " + value));
    }
}
