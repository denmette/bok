package dev.casteels.baropkamp.account;

import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * The User Account a Staff User signed in with.
 * @param signedInAt the moment of this sign-in, for the recent confirmation of UC-048 BR-002
 */
public record SignedInStaffUser(long userAccountId, String name, String email, boolean platformHost,
        OffsetDateTime signedInAt) implements Serializable {

    /** The same sign-in, with the name and email address the User Account has now (UC-048 A9, A10). */
    public SignedInStaffUser renamed(String newName, String newEmail) {
        return new SignedInStaffUser(userAccountId, newName, newEmail, platformHost, signedInAt);
    }
}
