package dev.casteels.baropkamp.account;

import static dev.casteels.baropkamp.db.Tables.KNOWN_DEVICE;

import java.time.OffsetDateTime;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

/**
 * The devices and browsers from which a User Account signed in before (UC-011 BR-006).
 */
@Repository
public class KnownDeviceRepository {

    private final DSLContext ctx;

    public KnownDeviceRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    public boolean isKnown(long userAccountId, String fingerprint, OffsetDateTime seenAfter) {
        // UC-011 BR-006: A device stays known while its last sign-in is less than a year ago.
        return ctx.fetchExists(KNOWN_DEVICE, KNOWN_DEVICE.USER_ACCOUNT_ID.eq(userAccountId)
                .and(KNOWN_DEVICE.DEVICE_FINGERPRINT.eq(fingerprint))
                .and(KNOWN_DEVICE.LAST_SEEN_AT.gt(seenAfter)));
    }

    /** Records the device as known, or as known again when its year had passed. */
    public void recordSeen(long userAccountId, String fingerprint, String description, OffsetDateTime seenAt) {
        ctx.insertInto(KNOWN_DEVICE)
                .set(KNOWN_DEVICE.USER_ACCOUNT_ID, userAccountId)
                .set(KNOWN_DEVICE.DEVICE_FINGERPRINT, fingerprint)
                .set(KNOWN_DEVICE.DEVICE_DESCRIPTION, description)
                .set(KNOWN_DEVICE.FIRST_SEEN_AT, seenAt)
                .set(KNOWN_DEVICE.LAST_SEEN_AT, seenAt)
                .onConflict(KNOWN_DEVICE.USER_ACCOUNT_ID, KNOWN_DEVICE.DEVICE_FINGERPRINT)
                .doUpdate()
                .set(KNOWN_DEVICE.LAST_SEEN_AT, seenAt)
                .set(KNOWN_DEVICE.DEVICE_DESCRIPTION, description)
                .execute();
    }
}
