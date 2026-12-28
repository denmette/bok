package dev.casteels.baropkamp.account;

import java.io.Serializable;

/**
 * The User Account a Staff User signed in with.
 */
public record SignedInStaffUser(long userAccountId, String name, String email, boolean platformHost) implements Serializable {
}
