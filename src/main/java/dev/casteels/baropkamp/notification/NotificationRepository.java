package dev.casteels.baropkamp.notification;

import static dev.casteels.baropkamp.db.Sequences.NOTIFICATION_GROUP_SEQ;
import static dev.casteels.baropkamp.db.Tables.NOTIFICATION;

import static org.jooq.impl.DSL.selectDistinct;
import static org.jooq.impl.DSL.selectOne;

import dev.casteels.baropkamp.db.tables.Notification;
import java.time.OffsetDateTime;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

/**
 * The entries of the Notification Centres.
 */
@Repository
public class NotificationRepository {

    private final DSLContext ctx;

    public NotificationRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    public long nextGroup() {
        return ctx.nextval(NOTIFICATION_GROUP_SEQ);
    }

    /**
     * Adds an acknowledgement-only Platform-Level Notification.
     * @return the id of the notification
     */
    public long insertPlatformLevelAcknowledgement(long recipientId, String type, String message, long group,
            OffsetDateTime createdAt) {
        return insertPlatformLevel(recipientId, type, message, false, group, createdAt);
    }

    /**
     * Adds an action-required Platform-Level Notification (NFR-009).
     * @return the id of the notification
     */
    public long insertPlatformLevelActionRequired(long recipientId, String type, String message, long group,
            OffsetDateTime createdAt) {
        return insertPlatformLevel(recipientId, type, message, true, group, createdAt);
    }

    private long insertPlatformLevel(long recipientId, String type, String message, boolean actionRequired,
            long group, OffsetDateTime createdAt) {
        return ctx.insertInto(NOTIFICATION)
                .set(NOTIFICATION.RECIPIENT_ID, recipientId)
                .set(NOTIFICATION.NOTIFICATION_TYPE, type)
                .set(NOTIFICATION.MESSAGE, message)
                .set(NOTIFICATION.ACTION_REQUIRED, actionRequired)
                .set(NOTIFICATION.PLATFORM_LEVEL, true)
                .set(NOTIFICATION.NOTIFICATION_GROUP, group)
                .set(NOTIFICATION.DECLINED, false)
                .set(NOTIFICATION.CREATED_AT, createdAt)
                .returning(NOTIFICATION.ID)
                .fetchSingle(NOTIFICATION.ID);
    }

    /**
     * Adds an acknowledgement-only notification that concerns no Activity and is not platform-level.
     * @return the id of the notification
     */
    public long insertAcknowledgement(long recipientId, String type, String message, long group,
            OffsetDateTime createdAt) {
        return ctx.insertInto(NOTIFICATION)
                .set(NOTIFICATION.RECIPIENT_ID, recipientId)
                .set(NOTIFICATION.NOTIFICATION_TYPE, type)
                .set(NOTIFICATION.MESSAGE, message)
                .set(NOTIFICATION.ACTION_REQUIRED, false)
                .set(NOTIFICATION.PLATFORM_LEVEL, false)
                .set(NOTIFICATION.NOTIFICATION_GROUP, group)
                .set(NOTIFICATION.DECLINED, false)
                .set(NOTIFICATION.CREATED_AT, createdAt)
                .returning(NOTIFICATION.ID)
                .fetchSingle(NOTIFICATION.ID);
    }

    /**
     * Adds to the Notification Centre of a new Platform Host a copy of every open Platform-Level Notification:
     * one per notification group that has an open copy which is not hidden, unless the recipient has one already.
     */
    public void copyOpenPlatformLevel(long recipientId) {
        Notification other = NOTIFICATION.as("other");
        ctx.insertInto(NOTIFICATION, NOTIFICATION.RECIPIENT_ID, NOTIFICATION.ACTIVITY_ID,
                        NOTIFICATION.APPROVAL_REQUEST_ID, NOTIFICATION.NOTIFICATION_TYPE, NOTIFICATION.MESSAGE,
                        NOTIFICATION.ACTION_REQUIRED, NOTIFICATION.PLATFORM_LEVEL, NOTIFICATION.NOTIFICATION_GROUP,
                        NOTIFICATION.DEADLINE, NOTIFICATION.CREATED_AT, NOTIFICATION.DECLINED)
                .select(selectDistinct(DSL.val(recipientId), NOTIFICATION.ACTIVITY_ID, NOTIFICATION.APPROVAL_REQUEST_ID,
                        NOTIFICATION.NOTIFICATION_TYPE, NOTIFICATION.MESSAGE, NOTIFICATION.ACTION_REQUIRED,
                        DSL.inline(true), NOTIFICATION.NOTIFICATION_GROUP, NOTIFICATION.DEADLINE,
                        NOTIFICATION.CREATED_AT, DSL.inline(false))
                        .on(NOTIFICATION.NOTIFICATION_GROUP)
                        .from(NOTIFICATION)
                        .where(NOTIFICATION.PLATFORM_LEVEL.isTrue())
                        // UC-049 BR-004: Handled ones are not copied.
                        .and(NOTIFICATION.HANDLED_AT.isNull())
                        .and(NOTIFICATION.HIDDEN_AT.isNull())
                        .andNotExists(selectOne().from(other)
                                .where(other.NOTIFICATION_GROUP.eq(NOTIFICATION.NOTIFICATION_GROUP))
                                .and(other.RECIPIENT_ID.eq(recipientId)))
                        .orderBy(NOTIFICATION.NOTIFICATION_GROUP, NOTIFICATION.ID))
                .execute();
    }

    public void markEmailSent(long id, OffsetDateTime sentAt) {
        ctx.update(NOTIFICATION).set(NOTIFICATION.EMAIL_SENT_AT, sentAt).where(NOTIFICATION.ID.eq(id)).execute();
    }

    /** Closes every open copy of the notifications of a type for an Activity with an outcome. */
    public void closeOpen(long activityId, String type, String outcome, OffsetDateTime handledAt) {
        // UC-040 BR-008: Every open copy of the group is closed in the same operation.
        ctx.update(NOTIFICATION)
                .set(NOTIFICATION.HANDLED_AT, handledAt)
                .set(NOTIFICATION.OUTCOME, outcome)
                .where(NOTIFICATION.ACTIVITY_ID.eq(activityId))
                .and(NOTIFICATION.NOTIFICATION_TYPE.eq(type))
                .and(NOTIFICATION.HANDLED_AT.isNull())
                .execute();
    }

    /** Hides the notifications of an Activity that are not platform-level from a recipient who lost its role. */
    public void hideActivityNotifications(long recipientId, long activityId, OffsetDateTime hiddenAt) {
        // UC-004 BR-003: A former Primary Supervisor without access no longer sees them.
        ctx.update(NOTIFICATION)
                .set(NOTIFICATION.HIDDEN_AT, hiddenAt)
                .where(NOTIFICATION.RECIPIENT_ID.eq(recipientId))
                .and(NOTIFICATION.ACTIVITY_ID.eq(activityId))
                .and(NOTIFICATION.PLATFORM_LEVEL.isFalse())
                .and(NOTIFICATION.HIDDEN_AT.isNull())
                .execute();
    }

    /**
     * Adds an acknowledgement-only notification about an Activity, which is not platform-level.
     * @return the id of the notification
     */
    public long insertActivityAcknowledgement(long recipientId, long activityId, String type, String message,
            long group, OffsetDateTime createdAt) {
        return ctx.insertInto(NOTIFICATION)
                .set(NOTIFICATION.RECIPIENT_ID, recipientId)
                .set(NOTIFICATION.ACTIVITY_ID, activityId)
                .set(NOTIFICATION.NOTIFICATION_TYPE, type)
                .set(NOTIFICATION.MESSAGE, message)
                .set(NOTIFICATION.ACTION_REQUIRED, false)
                .set(NOTIFICATION.PLATFORM_LEVEL, false)
                .set(NOTIFICATION.NOTIFICATION_GROUP, group)
                .set(NOTIFICATION.DECLINED, false)
                .set(NOTIFICATION.CREATED_AT, createdAt)
                .returning(NOTIFICATION.ID)
                .fetchSingle(NOTIFICATION.ID);
    }
}
