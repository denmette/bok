package dev.casteels.baropkamp.activity;

import java.io.Serializable;

/**
 * An Activity in which a Staff User holds a role.
 */
public record ActivityOfStaffUser(long id, String name, ActivityRoleType role) implements Serializable {
}
