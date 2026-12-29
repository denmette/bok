package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.activity.ActivityOfStaffUser;
import dev.casteels.baropkamp.activity.ActivityRoleRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * UC-016 Switch Selected Activity, and the choice of UC-011 A9.
 */
@Service
@Transactional(readOnly = true)
public class SelectedActivityService {

    private final ActivityRoleRepository activityRoleRepository;
    private final UserAccountRepository userAccountRepository;

    public SelectedActivityService(ActivityRoleRepository activityRoleRepository,
            UserAccountRepository userAccountRepository) {
        this.activityRoleRepository = activityRoleRepository;
        this.userAccountRepository = userAccountRepository;
    }

    /**
     * UC-016 step 2: every Activity that is not Anonymised in which the Staff User has a role, with that role.
     */
    public List<ActivityOfStaffUser> activities(long userAccountId) {
        return activityRoleRepository.findActivities(userAccountId);
    }

    /**
     * UC-016 step 4, UC-011 A9 steps 2–3: makes the Activity the Selected Activity and remembers it as the
     * Activity selected last.
     * @throws IllegalArgumentException when the Staff User has no role in it, or it is Anonymised
     */
    @Transactional
    public ActivityOfStaffUser select(long userAccountId, long activityId) {
        // UC-016 BR-002: No Activity in which the Staff User has no role can be selected.
        ActivityOfStaffUser selected = activityRoleRepository.findActivities(userAccountId).stream()
                .filter(activity -> activity.id() == activityId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No role in Activity " + activityId));
        // UC-011 BR-004: The selected Activity is remembered as the Activity selected last.
        userAccountRepository.setLastSelectedActivity(userAccountId, activityId);
        // UC-016 BR-001: the role in the Selected Activity, not in another, decides the permissions
        return selected;
    }
}
