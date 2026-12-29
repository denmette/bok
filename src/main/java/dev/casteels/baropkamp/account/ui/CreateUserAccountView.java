package dev.casteels.baropkamp.account.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.data.validator.StringLengthValidator;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import dev.casteels.baropkamp.account.CreateUserAccount;
import dev.casteels.baropkamp.account.CreatedUserAccount;
import dev.casteels.baropkamp.account.EmailAddressAlreadyUsedException;
import dev.casteels.baropkamp.account.UserAccountService;
import dev.casteels.baropkamp.account.UserAccountSummary;
import dev.casteels.baropkamp.ui.Bok;
import jakarta.annotation.security.RolesAllowed;

/**
 * UC-009 Create User Account.
 */
@Menu(title = "platform.create-user-account", order = 4, icon = "vaadin:user-card")
@Route(value = "user-accounts/new", layout = MainLayout.class)
@RolesAllowed("PLATFORM_HOST")
public class CreateUserAccountView extends VerticalLayout implements HasDynamicTitle {

    private final UserAccountService userAccountService;

    private final TextField name = new TextField();
    private final EmailField email = new EmailField();
    private final Paragraph result = new Paragraph();
    private final Binder<CreateUserAccount> binder = new Binder<>(CreateUserAccount.class);

    public CreateUserAccountView(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;

        name.setLabel(getTranslation("create-user-account.name"));
        email.setLabel(getTranslation("create-user-account.email"));
        // UC-009 A2: the field's own format check shows the message of the specification too
        email.setI18n(new EmailField.EmailFieldI18n()
                .setRequiredErrorMessage(getTranslation("create-user-account.email-missing"))
                .setPatternErrorMessage(getTranslation("create-user-account.email-invalid")));
        // UC-009 A4: A missing name or one longer than 100 characters is refused and marked.
        binder.forField(name)
                .asRequired(getTranslation("create-user-account.name-missing"))
                .withValidator(new StringLengthValidator(getTranslation("create-user-account.name-too-long"), 1, 100))
                .bind("name");
        // UC-009 A2: A missing, invalid or too long email address is refused and marked.
        binder.forField(email)
                .asRequired(getTranslation("create-user-account.email-missing"))
                .withValidator(new EmailValidator(getTranslation("create-user-account.email-invalid")))
                .withValidator(new StringLengthValidator(getTranslation("create-user-account.email-too-long"), 1, 254))
                .bind("email");

        Button create = new Button(getTranslation("create-user-account.create"), event -> create());
        create.addThemeVariants(ButtonVariant.PRIMARY);
        result.setId("create-user-account-result");

        setPadding(false);
        setSpacing(false);
        addClassName("bok-page");
        Div actions = Bok.actions(create);
        Div card = Bok.card(new FormLayout(name, email), result, actions);
        card.getStyle().set("max-width", "720px");
        add(new H1(getTranslation("create-user-account.title")), card);
    }

    private void create() {
        CreateUserAccount command;
        try {
            command = binder.writeRecord();
        }
        catch (ValidationException ex) {
            return;
        }
        try {
            CreatedUserAccount created = userAccountService.create(command, signedInPlatformHostId());
            binder.readRecord(new CreateUserAccount("", ""));
            if (created.invitationSent()) {
                result.setText("");
                Notification.show(getTranslation("create-user-account.created", created.userAccount().email()))
                        .addThemeVariants(NotificationVariant.SUCCESS);
            }
            else {
                // UC-009 A3: the User Account stays invited when the Invitation email was not sent
                result.setText(getTranslation("create-user-account.not-sent", created.userAccount().email()));
            }
        }
        catch (EmailAddressAlreadyUsedException ex) {
            UserAccountSummary existing = ex.existingUserAccount();
            // UC-009 BR-001: The existing User Account and its status are shown instead.
            result.setText(getTranslation("create-user-account.email-used", existing.name(), existing.email(),
                    getTranslation("user-account.status." + existing.status().value())));
            email.setInvalid(true);
            email.setErrorMessage(getTranslation("create-user-account.email-used-field"));
        }
    }

    private long signedInPlatformHostId() {
        // until sign-in (UC-011) defines its principal, the principal name is the email address
        String principal = new AuthenticationContext().getPrincipalName()
                .orElseThrow(() -> new IllegalStateException("No signed-in Platform Host"));
        return userAccountService.findByEmail(principal)
                .orElseThrow(() -> new IllegalStateException("No User Account for the signed-in Platform Host"))
                .id();
    }

    @Override
    public String getPageTitle() {
        return getTranslation("create-user-account.title");
    }
}
