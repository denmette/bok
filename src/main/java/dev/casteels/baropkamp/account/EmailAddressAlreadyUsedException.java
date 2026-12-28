package dev.casteels.baropkamp.account;

import dev.casteels.baropkamp.BusinessRuleException;

/**
 * UC-009 A1: a User Account with the email address exists; carries it so it can be shown.
 */
public class EmailAddressAlreadyUsedException extends BusinessRuleException {

    private final UserAccountSummary existingUserAccount;

    public EmailAddressAlreadyUsedException(UserAccountSummary existingUserAccount) {
        super("A User Account with the email address " + existingUserAccount.email() + " already exists.");
        this.existingUserAccount = existingUserAccount;
    }

    public UserAccountSummary existingUserAccount() {
        return existingUserAccount;
    }
}
