package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.activity.ActivityRoleRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * The Selected Activity a Staff User starts with after signing in (UC-011 BR-004), also after completing a User
 * Account (UC-010 step 8). Runs inside the sign-in transaction.
 */
@Component
class ActivitySelection {

    private final ActivityRoleRepository activityRoleRepository;
    private final UserAccountRepository userAccountRepository;

    ActivitySelection(ActivityRoleRepository activityRoleRepository, UserAccountRepository userAccountRepository) {
        this.activityRoleRepository = activityRoleRepository;
        this.userAccountRepository = userAccountRepository;
    }

    // UC-011 BR-004: The Activity selected last, else the only one; with several, the Staff User chooses (A9).
    SignInOutcome.SignedIn signedIn(SignedInStaffUser staffUser, String deviceIdentifier,
            boolean secondFactorReminder) {
        long id = staffUser.userAccountId();
        List<ActivityOfStaffUser> activities = activityRoleRepository.findActivities(id);
        Optional<Long> last = userAccountRepository.findLastSelectedActivity(id);
        Optional<ActivityOfStaffUser> selected = activities.stream()
                .filter(activity -> last.filter(lastId -> lastId == activity.id()).isPresent())
                .findFirst();
        if (selected.isEmpty() && activities.size() == 1) {
            selected = Optional.of(activities.getFirst());
            userAccountRepository.setLastSelectedActivity(id, selected.get().id());
        }
        List<ActivityOfStaffUser> toChoose = selected.isEmpty() && activities.size() > 1 ? activities : List.of();
        return new SignInOutcome.SignedIn(staffUser, selected, toChoose, deviceIdentifier, secondFactorReminder);
    }
}
