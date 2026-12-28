package dev.casteels.baropkamp.account;

/**
 * The result of UC-009: the invited User Account and whether the Invitation email was sent.
 */
public record CreatedUserAccount(UserAccountSummary userAccount, boolean invitationSent) {
}
