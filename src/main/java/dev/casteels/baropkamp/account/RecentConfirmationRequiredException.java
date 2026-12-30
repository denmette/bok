package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-048 BR-002, A11: the change needs a sign-in less than 10 minutes ago, or a confirmation with a current
 * sign-in method first.
 */
public class RecentConfirmationRequiredException extends BusinessRuleException {

    public RecentConfirmationRequiredException() {
        super("The change needs a recent sign-in or a confirmation with a current sign-in method");
    }
}
