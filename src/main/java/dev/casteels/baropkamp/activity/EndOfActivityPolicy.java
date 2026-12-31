package dev.casteels.baropkamp.activity;

import java.util.Arrays;

/**
 * UC-005 BR-003: how the remaining balance is handled at the end of an Activity, stored with the value the entity
 * model names.
 */
public enum EndOfActivityPolicy {

    // UC-005 BR-003: Refund or Encourage Spending, nothing else
    REFUND("Refund"),
    ENCOURAGE_SPENDING("Encourage Spending");

    private final String value;

    EndOfActivityPolicy(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static EndOfActivityPolicy of(String value) {
        return Arrays.stream(values()).filter(policy -> policy.value.equals(value)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown End-of-Activity Policy " + value));
    }
}
