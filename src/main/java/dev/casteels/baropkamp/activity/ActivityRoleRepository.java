package dev.casteels.baropkamp.activity;

import static dev.casteels.baropkamp.db.Tables.ACTIVITY;
import static dev.casteels.baropkamp.db.Tables.ACTIVITY_ROLE;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

/**
 * The roles User Accounts hold in Activities.
 */
@Repository
public class ActivityRoleRepository {

    private final DSLContext ctx;

    public ActivityRoleRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /**
     * The Activities in which the User Account holds a role, by name.
     */
    public List<ActivityOfStaffUser> findActivities(long userAccountId) {
        return ctx.select(ACTIVITY.ID, ACTIVITY.NAME, ACTIVITY_ROLE.ROLE)
                .from(ACTIVITY_ROLE)
                .join(ACTIVITY).on(ACTIVITY.ID.eq(ACTIVITY_ROLE.ACTIVITY_ID))
                .where(ACTIVITY_ROLE.USER_ACCOUNT_ID.eq(userAccountId))
                // UC-011 BR-004: Sign-in selects only an Activity that is not Anonymised.
                .and(ACTIVITY.STATUS.ne(ActivityStatus.ANONYMISED))
                .orderBy(ACTIVITY.NAME, ACTIVITY.ID)
                .fetch(record -> new ActivityOfStaffUser(record.value1(), record.value2(),
                        ActivityRoleType.of(record.value3())));
    }

    public Optional<ActivityRoleType> findRole(long activityId, long userAccountId) {
        return ctx.select(ACTIVITY_ROLE.ROLE)
                .from(ACTIVITY_ROLE)
                .where(ACTIVITY_ROLE.ACTIVITY_ID.eq(activityId))
                .and(ACTIVITY_ROLE.USER_ACCOUNT_ID.eq(userAccountId))
                .fetchOptional(record -> ActivityRoleType.of(record.value1()));
    }

    public Optional<Long> findPrimarySupervisor(long activityId) {
        return ctx.select(ACTIVITY_ROLE.USER_ACCOUNT_ID)
                .from(ACTIVITY_ROLE)
                .where(ACTIVITY_ROLE.ACTIVITY_ID.eq(activityId))
                .and(ACTIVITY_ROLE.ROLE.eq(ActivityRoleType.PRIMARY_SUPERVISOR.value()))
                .fetchOptional(ACTIVITY_ROLE.USER_ACCOUNT_ID);
    }

    public void insert(long activityId, long userAccountId, ActivityRoleType role, OffsetDateTime grantedAt) {
        ctx.insertInto(ACTIVITY_ROLE)
                .set(ACTIVITY_ROLE.ACTIVITY_ID, activityId)
                .set(ACTIVITY_ROLE.USER_ACCOUNT_ID, userAccountId)
                .set(ACTIVITY_ROLE.ROLE, role.value())
                .set(ACTIVITY_ROLE.GRANTED_AT, grantedAt)
                .execute();
    }

    public void changeRole(long activityId, long userAccountId, ActivityRoleType role) {
        ctx.update(ACTIVITY_ROLE)
                .set(ACTIVITY_ROLE.ROLE, role.value())
                .where(ACTIVITY_ROLE.ACTIVITY_ID.eq(activityId))
                .and(ACTIVITY_ROLE.USER_ACCOUNT_ID.eq(userAccountId))
                .execute();
    }

    public void delete(long activityId, long userAccountId) {
        ctx.deleteFrom(ACTIVITY_ROLE)
                .where(ACTIVITY_ROLE.ACTIVITY_ID.eq(activityId))
                .and(ACTIVITY_ROLE.USER_ACCOUNT_ID.eq(userAccountId))
                .execute();
    }
}
