package dev.casteels.baropkamp.account;

import java.io.Serializable;
import java.time.Duration;
import java.time.OffsetDateTime;

/**
 * UC-048 BR-002: the Staff User confirmed with a current sign-in method, for the one change that asked for it.
 * Only {@link OwnUserAccountService} creates one, after checking the sign-in method.
 */
public final class RecentConfirmation implements Serializable {

    private static final Duration RECENT = Duration.ofMinutes(10);

    private final long userAccountId;
    private final OffsetDateTime confirmedAt;

    RecentConfirmation(long userAccountId, OffsetDateTime confirmedAt) {
        this.userAccountId = userAccountId;
        this.confirmedAt = confirmedAt;
    }

    // UC-048 BR-002: a sign-in less than 10 minutes ago, or a confirmation with a current sign-in method
    static void require(SignedInStaffUser staffUser, RecentConfirmation confirmation, OffsetDateTime now) {
        boolean confirmed = confirmation != null && confirmation.userAccountId == staffUser.userAccountId()
                && isRecent(confirmation.confirmedAt, now);
        if (!isRecent(staffUser.signedInAt(), now) && !confirmed) {
            throw new RecentConfirmationRequiredException();
        }
    }

    // UC-048 BR-002: removing a sign-in method or the Second Factor always asks for the confirmation
    static void requireConfirmed(SignedInStaffUser staffUser, RecentConfirmation confirmation, OffsetDateTime now) {
        if (confirmation == null || confirmation.userAccountId != staffUser.userAccountId()
                || !isRecent(confirmation.confirmedAt, now)) {
            throw new RecentConfirmationRequiredException();
        }
    }

    static boolean isRecent(OffsetDateTime moment, OffsetDateTime now) {
        return moment != null && moment.isAfter(now.minus(RECENT));
    }
}
