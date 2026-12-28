package dev.casteels.baropkamp.account;

/**
 * A User Account as the Platform Host sees it in a list or next to a refused creation.
 */
public record UserAccountSummary(long id, String name, String email, UserAccountStatus status) {
}
