# Entity Model

## Entity Relationship Diagram

```mermaid
erDiagram
    USER_ACCOUNT ||--o{ SIGN_IN_METHOD : "signs in with"
    SIGN_IN_METHOD ||--o{ RECOVERY_CODE : "is recovered with"
    USER_ACCOUNT ||--o{ KNOWN_DEVICE : "is used on"
    USER_ACCOUNT ||--o{ INVITATION : "receives"
    USER_ACCOUNT ||--o{ PLATFORM_BOOTSTRAP : "is first Platform Host of"
    USER_ACCOUNT ||--o{ PASSWORD_RESET : "requests"
    USER_ACCOUNT ||--o{ EMAIL_CHANGE_REQUEST : "requests"
    USER_ACCOUNT ||--o{ ACTIVITY_ROLE : "holds"
    USER_ACCOUNT ||--o{ NOTIFICATION : "receives"
    USER_ACCOUNT o|--o{ PENDING_ASSIGNMENT : "records"
    USER_ACCOUNT o|--o{ SECURITY_AUDIT_LOG_ENTRY : "is subject or actor of"
    USER_ACCOUNT o|--o{ ACTIVITY_REGISTRATION_REQUEST : "submits or decides"
    USER_ACCOUNT ||--o{ ERASURE_EXCLUSION : "records"
    ACTIVITY_REGISTRATION_REQUEST o|--o| ACTIVITY : "results in"
    ACTIVITY o|--o{ USER_ACCOUNT : "is last selected by"
    USER_ACCOUNT o|--o{ ACTIVITY : "stops"
    ACTIVITY ||--o{ ACTIVITY_ROLE : "grants"
    ACTIVITY ||--o{ PENDING_ASSIGNMENT : "awaits"
    ACTIVITY ||--o{ EXTENSION : "is extended by"
    USER_ACCOUNT o|--o{ EXTENSION : "uses"
    ACTIVITY ||--o{ RETENTION_WARNING : "is warned by"
    ACTIVITY o|--o{ NOTIFICATION : "concerns"
    ACTIVITY o|--o{ SECURITY_AUDIT_LOG_ENTRY : "concerns"
    ACTIVITY ||--o{ CATEGORY : "offers"
    CATEGORY ||--o{ PRODUCT : "groups"
    ACTIVITY ||--o{ FAMILY : "records"
    ACTIVITY ||--o{ PARTICIPANT : "has"
    ACTIVITY ||--o{ WALLET : "holds"
    FAMILY o|--o{ PARTICIPANT : "links"
    FAMILY o|--o{ WALLET : "shares money in"
    WALLET ||--o| PARTICIPANT : "is individual wallet of"
    WALLET ||--o{ FAMILY_WALLET_MEMBERSHIP : "is shared through"
    PARTICIPANT ||--o| FAMILY_WALLET_MEMBERSHIP : "shares a family wallet through"
    USER_ACCOUNT o|--o{ FAMILY_WALLET_MEMBERSHIP : "links"
    ACTIVITY ||--o{ BAR_SESSION : "runs"
    ACTIVITY ||--o{ TOP_UP : "records"
    ACTIVITY ||--o{ SALE : "records"
    ACTIVITY ||--o{ REFUND : "records"
    ACTIVITY ||--o{ CORRECTION : "records"
    ACTIVITY ||--o{ APPROVAL_REQUEST : "receives"
    WALLET o|--o{ TOP_UP : "receives"
    WALLET o|--o{ SALE_PAYMENT : "pays"
    WALLET o|--o{ REFUND : "returns money through"
    WALLET o|--o{ RESERVATION : "sets aside"
    WALLET o|--o{ CORRECTION_PAYMENT : "is changed by"
    ACTIVITY ||--o{ FAMILY_WALLET_TRANSFER : "records"
    WALLET ||--o| FAMILY_WALLET_TRANSFER : "ends with"
    WALLET o|--o{ FAMILY_WALLET_TRANSFER : "takes over balance through"
    BAR_SESSION ||--o{ SALE : "contains"
    BAR_SESSION ||--o{ APPROVAL_REQUEST : "contains"
    PARTICIPANT o|--o{ SALE : "buys"
    PARTICIPANT o|--o{ APPROVAL_REQUEST : "is subject of"
    SALE ||--|{ SALE_LINE : "consists of"
    SALE ||--o{ SALE_PAYMENT : "is paid by"
    PRODUCT ||--o{ SALE_LINE : "is sold in"
    PRODUCT ||--o{ APPROVAL_REQUEST : "is requested in"
    APPROVAL_REQUEST ||--o{ RESERVATION : "reserves"
    APPROVAL_REQUEST o|--o| SALE : "completes as"
    APPROVAL_REQUEST o|--o{ NOTIFICATION : "is announced by"
    TOP_UP o|--o{ CORRECTION : "is corrected by"
    SALE o|--o{ CORRECTION : "is corrected by"
    REFUND o|--o| CORRECTION : "is reversed by"
    CORRECTION ||--o{ CORRECTION_LINE : "reduces"
    SALE_LINE ||--o{ CORRECTION_LINE : "is reduced by"
    CORRECTION ||--|{ CORRECTION_PAYMENT : "returns or takes"
    USER_ACCOUNT ||--o{ TOP_UP : "records"
    USER_ACCOUNT ||--o{ SALE : "records"
    USER_ACCOUNT ||--o{ REFUND : "records"
    USER_ACCOUNT ||--o{ CORRECTION : "records"
    USER_ACCOUNT ||--o{ FAMILY_WALLET_TRANSFER : "records"
    USER_ACCOUNT ||--o{ APPROVAL_REQUEST : "creates or decides"
    ACTIVITY ||--o| ACTIVITY_TOTAL : "keeps"
    ACTIVITY ||--o{ PRODUCT_STATISTIC : "keeps"
    ACTIVITY ||--o{ AGE_BAND_TREND : "keeps"
    PRODUCT ||--o{ PRODUCT_STATISTIC : "is summarised in"
    PRODUCT ||--o{ AGE_BAND_TREND : "is summarised in"
    SCHEDULER_RUN
```

## Accounts And Access

### USER_ACCOUNT

The platform-wide account of a Staff User, one per email address, kept as an anonymous record after deletion.

| Attribute                 | Description                                                                 | Data Type | Length/Precision | Validation Rules                                     |
|---------------------------|-----------------------------------------------------------------------------|-----------|------------------|------------------------------------------------------|
| id                        | Unique identifier; the anonymous reference that remains after deletion      | Long      | 19               | Primary Key, Sequence                                |
| public_id | Random public identifier (UUID v4) used wherever the User Account is named in an address or sent to a device; the id never leaves the server; replaced by a new value when the User Account is deleted | String | 36 | Not Null, Unique |
| email                     | Email address, compared ignoring upper and lower case; empty after deletion | String    | 254              | Optional, Unique, Format: Email                      |
| name                      | Full name of the Staff User; empty after deletion                           | String    | 100              | Optional                                             |
| status                    | State of the User Account                                                   | String    | 20               | Not Null, Values: Invited, Active, Disabled, Deleted |
| platform_host             | Whether the User Account holds the Platform Host role                       | Boolean   | 1                | Not Null                                             |
| completed_at              | Time the Invitation was completed; empty while never completed              | DateTime  | -                | Optional                                             |
| disabled_reason           | Reason the Platform Host entered when disabling                             | String    | 500              | Optional                                             |
| disabled_at               | Time the User Account was disabled                                          | DateTime  | -                | Optional                                             |
| last_selected_activity_id | Activity the Staff User selected last                                       | Long      | 19               | Optional, Foreign Key (ACTIVITY.id)                  |
| last_sign_in_at           | Time of the last successful sign-in                                         | DateTime  | -                | Optional                                             |
| passkey_user_handle       | Random user handle a Passkey device keeps for this account, never derived from id; set at the first Passkey | String | 100 | Optional, Unique                           |
| created_at                | Time the User Account was created                                           | DateTime  | -                | Not Null                                             |
| deleted_at                | Time the User Account was deleted                                           | DateTime  | -                | Optional                                             |

#### Constraints

- email is unique on its lower-case value; email and name are set unless status is Deleted, and empty when it is.
- disabled_reason and disabled_at are set exactly when status is Disabled.
- passkey_user_handle is 64 random bytes, written base64url-encoded, and emptied when status becomes Deleted.
- deleted_at is set exactly when status is Deleted; a Deleted User Account has platform_host false and no SIGN_IN_METHOD, KNOWN_DEVICE, INVITATION, PASSWORD_RESET, EMAIL_CHANGE_REQUEST, ACTIVITY_ROLE or NOTIFICATION rows.
- status becomes Disabled only through a Platform Host with a reason, never automatically (UC-013 BR-004).
- At least one User Account with status Active has platform_host true (UC-013 BR-002).
- A Disabled User Account has platform_host false and no ACTIVITY_ROLE; restoring it sets neither again (UC-013 BR-005, UC-014 BR-001).

### SIGN_IN_METHOD

A way in which a User Account signs in: an Identity Provider link, a Passkey or a password, with a Second Factor when one is set up.

| Attribute                | Description                                                              | Data Type | Length/Precision | Validation Rules                                       |
|--------------------------|--------------------------------------------------------------------------|-----------|------------------|--------------------------------------------------------|
| id                       | Unique identifier                                                        | Long      | 19               | Primary Key, Sequence                                  |
| user_account_id          | User Account that signs in with this method                              | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id)                |
| method_type              | Kind of sign-in method                                                   | String    | 20               | Not Null, Values: Identity Provider, Passkey, Password |
| provider_name            | Name of the Identity Provider                                            | String    | 50               | Optional                                               |
| external_subject         | Identifier of the person at the Identity Provider                        | String    | 255              | Optional                                               |
| credential               | Passkey public key or securely stored password                           | String    | 500              | Optional                                               |
| second_factor_credential | Encrypted secret of the Second Factor of a password, when one is set up (C-024) | String    | 500              | Optional                                               |
| passkey_credential_id    | Identifier of a Passkey, which the device sends at every sign-in         | String    | 1400             | Optional, Unique                                       |
| passkey_signature_count  | Signature counter the device reported at the last sign-in with the Passkey | Long    | 19               | Optional                                               |
| passkey_backup_eligible  | Whether the Passkey can be synchronised between devices                  | Boolean   | 1                | Optional                                               |
| passkey_backed_up        | Whether the Passkey was synchronised at the last sign-in                 | Boolean   | 1                | Optional                                               |
| passkey_user_verified    | Whether the device verified the person (PIN, fingerprint) when the Passkey was registered | Boolean | 1  | Optional                                               |
| passkey_label            | Name of the Passkey, suggested as the browser and operating system it was added on and changeable by the Staff User, shown in the list of sign-in methods (UC-048 BR-007) | String | 50 | Optional |
| passkey_last_used_at     | Time of the last successful sign-in with the Passkey (UC-011 step 6)     | DateTime  | -                | Optional                                               |
| enabled                  | Whether the method can be used; false while the User Account is disabled | Boolean   | 1                | Not Null                                               |
| created_at               | Time the method was registered                                           | DateTime  | -                | Not Null                                               |

#### Constraints

- An Identity Provider method has provider_name and external_subject; provider_name and external_subject are unique together.
- A Passkey method added from now on has a passkey_label of 1 to 50 characters without spaces at the start or end (UC-048 BR-007); only Passkey methods have a passkey_last_used_at.
- A Passkey method has a credential (the public key), a passkey_credential_id, a passkey_signature_count and the three passkey flags; the device knows its User Account by the random user_account.passkey_user_handle, with the email address as username and the name to show, never by the id.
- A Password method has a credential, stored only as an Argon2id hash (NFR-012); its second_factor_credential is set when a Second Factor is set up (UC-046), and always for a User Account with the Platform Host role from its first password sign-in after the role was granted or after a reset (UC-011 A13, UC-049 BR-002, UC-051 BR-003; NFR-013); it is emptied when the Second Factor is removed (UC-048 A4) or reset (UC-051).

### RECOVERY_CODE

A single-use code of the current set of a Second Factor, with which a Staff User signs in in place of the verification code (UC-046 BR-004, UC-011 BR-011).

| Attribute         | Description                                                               | Data Type | Length/Precision | Validation Rules                          |
|-------------------|---------------------------------------------------------------------------|-----------|------------------|-------------------------------------------|
| id                | Unique identifier                                                         | Long      | 19               | Primary Key, Sequence                     |
| sign_in_method_id | Password sign-in method whose Second Factor the code belongs to           | Long      | 19               | Not Null, Foreign Key (SIGN_IN_METHOD.id) |
| code_hash         | Securely stored code, only as a one-way hash, never in a readable form    | String    | 128              | Not Null                                  |
| created_at        | Time the set of the code was made                                         | DateTime  | -                | Not Null                                  |
| used_at           | Time the code was used at a sign-in                                       | DateTime  | -                | Optional                                  |

#### Constraints

- A RECOVERY_CODE belongs only to a Password method whose second_factor_credential is set.
- A set has exactly 10 codes with the same created_at, and a Password method has rows of one set only: making a Second Factor or a new set removes every earlier row in the same operation (UC-046 BR-004, UC-048 A3, A17).
- Removing or resetting the Second Factor removes every row of its Password method in the same operation (UC-048 A4, UC-051 BR-003).
- used_at is set once, at the sign-in that uses the code, and never emptied; a code with used_at set never signs in again (UC-011 BR-011).
- The number of unused codes shown in "Mijn account" is the number of rows of the Password method without used_at (UC-048 step 2).

### KNOWN_DEVICE

A device or browser from which a User Account has signed in before, used to detect a sign-in from a new device.

| Attribute          | Description                               | Data Type | Length/Precision | Validation Rules                        |
|--------------------|-------------------------------------------|-----------|------------------|-----------------------------------------|
| id                 | Unique identifier                         | Long      | 19               | Primary Key, Sequence                   |
| user_account_id    | User Account that signed in on the device | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id) |
| device_fingerprint | Hash of the identifier stored in the browser for one year (UC-011 BR-006) | String    | 255              | Not Null                                |
| first_seen_at      | Time of the first sign-in from the device | DateTime  | -                | Not Null                                |
| last_seen_at       | Time of the last successful sign-in from the device; the identifier in the browser is valid for one year after it (UC-011 BR-006) | DateTime  | -                | Not Null                                |
| device_description | Browser and operating system as the sign-in notification names them, such as Firefox op macOS (UC-011 BR-007) | String    | 100              | Not Null                                |

#### Constraints

- user_account_id and device_fingerprint are unique together.
- last_seen_at is not before first_seen_at; a device whose last_seen_at is one year old or older is no longer known (UC-011 BR-006).

### PASSWORD_SIGN_IN_FAILURE

A failed password sign-in for an email address, kept for 15 minutes to decide a block (UC-011 BR-002).

| Attribute     | Description                                             | Data Type | Length/Precision | Validation Rules       |
|---------------|---------------------------------------------------------|-----------|------------------|------------------------|
| id            | Unique identifier                                       | Long      | 19               | Primary Key, Sequence  |
| email_address | Email address entered, in lower case                    | String    | 254              | Not Null, Format: Email |
| failed_at     | Moment of the failed password sign-in                   | DateTime  | -                | Not Null               |

#### Constraints

- A failure counts while it is less than 15 minutes old; it is removed when it is 15 minutes old, when the address is blocked, and when the User Account of the address signs in successfully by any sign-in method.
- No failure is recorded while password sign-in for the address is blocked.

### PASSWORD_SIGN_IN_BLOCK

A temporary block of password sign-in for an email address after a fifth failed password sign-in while four earlier ones are less than 15 minutes old (UC-011 BR-002).

| Attribute     | Description                                             | Data Type | Length/Precision | Validation Rules               |
|---------------|---------------------------------------------------------|-----------|------------------|--------------------------------|
| id            | Unique identifier                                       | Long      | 19               | Primary Key, Sequence          |
| email_address | Email address entered, in lower case                    | String    | 254              | Not Null, Unique, Format: Email |
| blocked_until | End of the block, 15 minutes after the fifth failure    | DateTime  | -                | Not Null                       |

#### Constraints

- An attempt is blocked while it is before blocked_until; the block is removed from blocked_until on.

### INVITATION

A single-use link, valid for 14 days, with which a person completes an invited User Account.

| Attribute       | Description                                    | Data Type | Length/Precision | Validation Rules                        |
|-----------------|------------------------------------------------|-----------|------------------|-----------------------------------------|
| id              | Unique identifier                              | Long      | 19               | Primary Key, Sequence                   |
| user_account_id | Invited User Account                           | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id) |
| token_hash      | Securely stored token of the link              | String    | 128              | Not Null, Unique                        |
| handover_at     | Moment the Invitation email was handed to the Email Service, in whole seconds | DateTime  | -                | Not Null                                |
| expires_at      | Expiry moment, 14 days after handover_at; the Invitation is valid only before it | DateTime  | -                | Not Null                                |
| used_at         | Time the Invitation was used                   | DateTime  | -                | Optional                                |
| invalidated_at  | Time a resent Invitation made this one invalid | DateTime  | -                | Optional                                |

#### Constraints

- expires_at is exactly 14 days after handover_at, and is the moment the Invitation email states (UC-009 BR-003).
- An Invitation is valid only while the current moment is before expires_at; at expires_at and later it is refused (UC-010 BR-001).
- An Invitation is recorded only after the Email Service accepted its email; handover_at is the moment the application handed it over, never a later delivery moment (UC-009 BR-004).
- used_at and invalidated_at are never both set.
- A User Account has at most one Invitation that is neither used, invalidated nor expired; sending a new one sets invalidated_at on every earlier one in the same operation (UC-043 BR-002).
- No Invitation is sent while the User Account is Disabled; restoring a never-completed User Account sends a new Invitation and sets invalidated_at on every earlier one (UC-014 BR-002).

### PLATFORM_BOOTSTRAP

The one-time start of a new installation that names the User Account of the first Platform Host (UC-000).

| Attribute       | Description                                                             | Data Type | Length/Precision | Validation Rules                        |
|-----------------|-------------------------------------------------------------------------|-----------|------------------|-----------------------------------------|
| id              | Unique identifier                                                       | Long      | 19               | Primary Key, Sequence                   |
| user_account_id | User Account of the first Platform Host                                 | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id) |
| started_at      | Time the Deployment Operator started the Platform Bootstrap             | DateTime  | -                | Not Null                                |
| completed_at    | Time the Invitation was completed and the Platform Host role granted    | DateTime  | -                | Optional                                |
| closed_at       | Time a started Platform Bootstrap without valid Invitation was replaced | DateTime  | -                | Optional                                |

#### Constraints

- completed_at and closed_at are never both set.
- At most one Platform Bootstrap has completed_at set, and at most one has neither completed_at nor closed_at (UC-000 BR-002).
- A Platform Bootstrap starts only while no User Account has platform_host true and none has completed_at set (UC-000 BR-001).
- completed_at is set, platform_host of its User Account set to true and the completion recorded in the Security Audit Log in one operation, when the User Account completes its Invitation (UC-000 BR-003, UC-010).

### PASSWORD_RESET

A single-use link, valid for 60 minutes, with which a Staff User sets a new password.

| Attribute       | Description                                    | Data Type | Length/Precision | Validation Rules                        |
|-----------------|------------------------------------------------|-----------|------------------|-----------------------------------------|
| id              | Unique identifier                              | Long      | 19               | Primary Key, Sequence                   |
| user_account_id | User Account whose password is reset           | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id) |
| token_hash      | Securely stored token of the link              | String    | 128              | Not Null, Unique                        |
| requested_at    | Time the reset was requested                   | DateTime  | -                | Not Null                                |
| expires_at      | End of validity, 60 minutes after requested_at | DateTime  | -                | Not Null                                |
| used_at         | Time the link was used                         | DateTime  | -                | Optional                                |

#### Constraints

- expires_at is exactly 60 minutes after requested_at.

### EMAIL_CHANGE_REQUEST

A single-use link, valid for 24 hours, with which a Staff User confirms a new email address of their own User Account (UC-048 BR-005).

| Attribute       | Description                                                                   | Data Type | Length/Precision | Validation Rules                        |
|-----------------|-------------------------------------------------------------------------------|-----------|------------------|-----------------------------------------|
| id              | Unique identifier                                                             | Long      | 19               | Primary Key, Sequence                   |
| user_account_id | User Account whose email address changes                                      | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id) |
| new_email       | New email address the link was sent to                                        | String    | 254              | Not Null, Format: Email                 |
| token_hash      | Securely stored token of the link                                             | String    | 128              | Not Null, Unique                        |
| requested_at    | Moment the email with the link was handed to the Email Service, in whole seconds | DateTime | -             | Not Null                                |
| expires_at      | End of validity, 24 hours after requested_at; the link is valid only before it | DateTime  | -                | Not Null                                |
| used_at         | Time the link was used and the email address changed                          | DateTime  | -                | Optional                                |
| device_description | Browser and operating system the change was requested from, as UC-011 BR-007 names them (UC-048 BR-003) | String | 100 | Not Null |

#### Constraints

- expires_at is exactly 24 hours after requested_at; the link is valid only while the current moment is before expires_at, and at expires_at and later it is refused (UC-048 BR-005).
- A request is recorded only after the Email Service accepted its email (UC-048 A16).
- A User Account has at most one request that is neither used nor expired; a new request removes the earlier open one in the same operation (UC-048 BR-005).
- used_at is set, and USER_ACCOUNT.email set to new_email, in one operation, only when the link is opened by the same User Account and no other User Account uses new_email, ignoring upper and lower case (UC-009 BR-001).

### ACTIVITY_ROLE

A role a User Account holds in one Activity.

| Attribute       | Description                        | Data Type | Length/Precision | Validation Rules                                                   |
|-----------------|------------------------------------|-----------|------------------|--------------------------------------------------------------------|
| id              | Unique identifier                  | Long      | 19               | Primary Key, Sequence                                              |
| activity_id     | Activity in which the role applies | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id)                                |
| user_account_id | User Account that holds the role   | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id)                            |
| role            | Role in the Activity               | String    | 30               | Not Null, Values: Primary Supervisor, Assistant Supervisor, Member |
| granted_at      | Time the role was granted          | DateTime  | -                | Not Null                                                           |
| granted_by_id   | Staff User who granted the role    | Long      | 19               | Optional, Foreign Key (USER_ACCOUNT.id)                            |

#### Constraints

- activity_id and user_account_id are unique together: one role per User Account per Activity.
- An Activity has at most one role Primary Supervisor (unique on activity_id where role is Primary Supervisor).
- An Activity in status Active, Completed or Interrupted has exactly one role Primary Supervisor until it is Anonymised; the role is replaced in one operation, never removed first (UC-004 BR-003).
- A role is held only by a User Account with status Active; disabling or deleting a User Account removes all its roles (UC-013 BR-005).
- When a User Account that holds a Member or Assistant Supervisor role is appointed Primary Supervisor of the same Activity, its row changes to Primary Supervisor in one operation and the role change is logged (UC-004 A6, BR-005).
- granted_by_id is empty only for a role created by claiming a Pending Assignment, whose creator is in the Security Audit Log; a Primary Supervisor role assigned at once by the Platform Host (UC-004 A8) has the Platform Host as granted_by_id.

### PENDING_ASSIGNMENT

A role in an Activity recorded for an email address and not yet claimed.

| Attribute                   | Description                                                                                 | Data Type | Length/Precision | Validation Rules                                                   |
|-----------------------------|---------------------------------------------------------------------------------------------|-----------|------------------|--------------------------------------------------------------------|
| id                          | Unique identifier                                                                           | Long      | 19               | Primary Key, Sequence                                              |
| activity_id                 | Activity in which the role applies                                                          | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id)                                |
| email                       | Email address that claims the role, compared ignoring upper and lower case                  | String    | 254              | Not Null, Format: Email                                            |
| role                        | Role the email address receives                                                             | String    | 30               | Not Null, Values: Primary Supervisor, Member                       |
| former_primary_keeps_member | For a Primary Supervisor replacement: whether the former Primary Supervisor stays a Member | Boolean   | 1                | Optional                                                           |
| created_at                  | Time the assignment was recorded                                                            | DateTime  | -                | Not Null                                                           |
| created_by_id               | Staff User who recorded the assignment                                                      | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id)                            |

#### Constraints

- activity_id and email are unique together, ignoring upper and lower case; appointing a Primary Supervisor for an email address that already has a Pending Assignment in the Activity changes its role to Primary Supervisor instead of adding a row, logs the change and sends a new Invitation to an invited User Account (UC-004 A7, BR-006); for an active User Account the row is replaced by the Primary Supervisor ACTIVITY_ROLE in one operation, without an Invitation (UC-004 A8).
- role is never Assistant Supervisor: an Assistant Supervisor is appointed only from a claimed Member role (UC-019 A1).
- former_primary_keeps_member is set exactly when role is Primary Supervisor and the Activity already has a Primary Supervisor; it is chosen explicitly, never by default (UC-004 BR-003).
- Disabling a User Account removes every Pending Assignment for its email address and logs each as Assignment Withdrawn; Pending Assignments recorded while it is Disabled stay (UC-013 BR-005, UC-008 BR-004).
- A Pending Assignment has no foreign key to USER_ACCOUNT: it is matched by email address, so it never creates or reveals a User Account (UC-008 BR-002).
- A Pending Assignment is removed in the same operation that creates the ACTIVITY_ROLE when it is claimed, or when it is withdrawn.

### NOTIFICATION

An entry in the Notification Centre of a Staff User.

| Attribute           | Description                                                          | Data Type | Length/Precision | Validation Rules                            |
|---------------------|----------------------------------------------------------------------|-----------|------------------|---------------------------------------------|
| id                  | Unique identifier                                                    | Long      | 19               | Primary Key, Sequence                       |
| recipient_id        | Staff User who receives the notification                             | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id)     |
| activity_id         | Activity the notification concerns                                   | Long      | 19               | Optional, Foreign Key (ACTIVITY.id)         |
| approval_request_id | Approval Request the notification is about                           | Long      | 19               | Optional, Foreign Key (APPROVAL_REQUEST.id) |
| notification_type   | Kind of event, for example Approval Request or Anonymisation Warning | String    | 50               | Not Null                                    |
| message             | What happened, without Participant data                              | String    | 500              | Not Null                                    |
| action_required     | True when actionable, false when acknowledgement-only                | Boolean   | 1                | Not Null                                    |
| platform_level      | Whether it was sent to the recipient as Platform Host                | Boolean   | 1                | Not Null                                    |
| notification_group  | Identifier shared by every copy of one event sent to several recipients | Long   | 19               | Not Null                                    |
| outcome             | Recorded outcome of a copy closed without the recipient acting       | String    | 30               | Optional, Values: Completed Elsewhere, Not Applicable |
| deadline            | Time by which the action is due                                      | DateTime  | -                | Optional                                    |
| created_at          | Time the notification was added                                      | DateTime  | -                | Not Null                                    |
| email_sent_at       | Time the matching email was handed to the Email Service              | DateTime  | -                | Optional                                    |
| read_at             | Time the Staff User read it                                          | DateTime  | -                | Optional                                    |
| handled_at          | Time the related task was handled, declined or acknowledged          | DateTime  | -                | Optional                                    |
| declined            | Whether an actionable notification was closed without acting (A5)    | Boolean   | 1                | Not Null                                    |
| hidden_at           | Time it was hidden because the recipient lost the role it needs      | DateTime  | -                | Optional                                    |

#### Constraints

- message holds no Participant data; Participant details of an Approval Request are shown through approval_request_id, so they disappear with the link.
- An actionable notification stays open while handled_at is empty (UC-040 BR-001).
- Every copy of one event shares notification_group; copies of different events never do, also when they share activity_id and notification_type (UC-040 BR-008).
- When the platform-level action of a platform_level notification is completed, through the notification or outside it, or becomes impossible or no longer needed, every open copy with the same notification_group gets handled_at and an outcome in that same operation and is no longer actionable; the rows stay as history (UC-040 BR-008). The no-Primary-Supervisor group closes only when an ACTIVITY_ROLE Primary Supervisor exists for the Activity, never on a PENDING_ASSIGNMENT or INVITATION.
- outcome is set only together with handled_at on a copy closed by UC-040 BR-008.
- action_required records whether the notification was actionable when it was created; whether the recipient can still act is judged from the current ACTIVITY_ROLE when it is listed or opened, and a notification whose task the recipient's current role does not allow is listed and handled as acknowledgement-only (UC-040 step 2, A4). action_required is true only when the recipient can perform a permitted action for the notification; technical notifications of a failed or delayed Anonymisation or an undeliverable warning, which the Scheduler retries, have action_required false (UC-040 BR-006).
- Opening a notification with activity_id other than the recipient's Selected Activity sets the Selected Activity (USER_ACCOUNT.last_selected_activity_id) to activity_id first, and only when its task is an operation in that Activity for which the recipient has the ACTIVITY_ROLE it needs; a platform-level action never changes it (UC-040 BR-005).
- platform_level is true only when the recipient has platform_host set; its message may contain the involved Staff User's name, the email address when it is needed to restore a disabled User Account, the names of the Activities involved, what happened, the deadline, the retention status and Extensions used, and the required platform-level action (UC-040 BR-004).
- declined is true only when handled_at is set, and only when an actionable notification was declined or acknowledged without acting (UC-040 A5); acknowledging an acknowledgement-only notification leaves it false, also one that was actionable when created but whose task the recipient's current role no longer allows (UC-040 A4), and one completed elsewhere (UC-040 A2, A6).
- A notification with hidden_at set is never listed or opened. hidden_at is set on every platform_level notification of a User Account that loses platform_host, and on every notification that is not platform_level of an Activity whose ACTIVITY_ROLE the recipient loses, except the acknowledgement-only notification of the removal; Platform-Level Notifications do not follow Activity roles (UC-040 BR-003, BR-007).
- No platform_level notification is created for a Disabled User Account; an open one of which no active Platform Host has a copy is added for every remaining active Platform Host before its recipient loses platform_host, is disabled or is deleted (UC-040 BR-007).
- Notifications are listed per recipient_id, whatever the Selected Activity; without an ACTIVITY_ROLE of the recipient in activity_id, opening one shows only its own fields and never data of the Activity (UC-040 BR-003).

### SECURITY_AUDIT_LOG_ENTRY

A record of a security-relevant event, kept only as long as necessary under a documented retention period.

| Attribute       | Description                                                                          | Data Type | Length/Precision | Validation Rules                                                                                                                                                                |
|-----------------|--------------------------------------------------------------------------------------|-----------|------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| id              | Unique identifier                                                                    | Long      | 19               | Primary Key, Sequence                                                                                                                                                           |
| event_type      | Kind of event                                                                        | String    | 30               | Not Null, Values: Sign-in, Failed Sign-in, Account Created, Password Changed, Role Change, Pending Assignment, Assignment Withdrawn, Account Disabled, Account Restored, Account Deleted, Access Removed, Erasure, Platform Bootstrap Completed, Second Factor Set Up, Second Factor Removed, Sign-in Method Added, Sign-in Method Removed, Email Changed, Recovery Code Used, Recovery Codes Replaced, Second Factor Reset |
| user_account_id | User Account the event concerns; the anonymous record after deletion                 | Long      | 19               | Optional, Foreign Key (USER_ACCOUNT.id)                                                                                                                                         |
| actor_id        | Staff User who caused the event; the anonymous record after deletion                 | Long      | 19               | Optional, Foreign Key (USER_ACCOUNT.id)                                                                                                                                         |
| activity_id     | Activity the event concerns                                                          | Long      | 19               | Optional, Foreign Key (ACTIVITY.id)                                                                                                                                             |
| subject_email   | Email address of a Pending Assignment or a failed sign-in without a matching account | String    | 254              | Optional, Format: Email                                                                                                                                                         |
| reason          | Reason of a disabling, or reference of an Erasure Request                            | String    | 500              | Optional                                                                                                                                                                        |
| details         | Role, method or other detail of the event, without erased data                       | String    | 500              | Optional                                                                                                                                                                        |
| occurred_at     | Time of the event                                                                    | DateTime  | -                | Not Null                                                                                                                                                                        |

#### Constraints

- An entry is never changed, except that subject_email is emptied when the person's data is deleted or erased; it is removed when its documented retention period ends (NFR-021).

## Activities

### ACTIVITY_REGISTRATION_REQUEST

A request to run an Activity on the platform, without Participant data.

| Attribute                | Description                                                  | Data Type | Length/Precision | Validation Rules                                           |
|--------------------------|--------------------------------------------------------------|-----------|------------------|------------------------------------------------------------|
| id                       | Unique identifier                                            | Long      | 19               | Primary Key, Sequence                                      |
| activity_name            | Proposed name of the Activity                                | String    | 100              | Not Null                                                   |
| planned_start_date       | Planned first day of the Activity                            | Date      | -                | Not Null                                                   |
| planned_end_date         | Planned last day of the Activity                             | Date      | -                | Not Null                                                   |
| location                 | Location of the Activity                                     | String    | 200              | Not Null                                                   |
| proposed_supervisor_name | Name of the proposed Supervisor                              | String    | 100              | Not Null                                                   |
| contact_email            | Address to which the decision is sent                        | String    | 254              | Not Null, Format: Email                                    |
| source                   | Where the request was submitted                              | String    | 20               | Not Null, Values: Public, Application                      |
| requester_id             | User Account of a Requester who submitted in the application | Long      | 19               | Optional, Foreign Key (USER_ACCOUNT.id)                    |
| status                   | State of the request                                         | String    | 20               | Not Null, Values: Unconfirmed, Pending, Approved, Rejected |
| confirmation_token_hash  | Securely stored token of the confirmation link               | String    | 128              | Optional, Unique                                           |
| confirmation_sent_at     | Time, in whole seconds, the confirmation email was handed to the Email Service | DateTime  | -                | Optional                                                   |
| confirmed_at             | Time the Requester confirmed the address                     | DateTime  | -                | Optional                                                   |
| submitted_at             | Time the request was submitted                               | DateTime  | -                | Not Null                                                   |
| decided_at               | Time the Platform Host decided                               | DateTime  | -                | Optional                                                   |
| decided_by_id            | Platform Host who decided                                    | Long      | 19               | Optional, Foreign Key (USER_ACCOUNT.id)                    |
| decision_explanation     | Explanation sent with the decision                           | String    | 1000             | Optional                                                   |

#### Constraints

- planned_end_date is on or after planned_start_date, and planned_start_date is today or later when submitted (UC-001 BR-002).
- A Public request starts Unconfirmed with confirmation_token_hash and confirmation_sent_at. An Application request has requester_id; it starts Pending without them when contact_email is the email address of the Requester's User Account, and otherwise Unconfirmed with them (UC-001 BR-006).
- An Unconfirmed request whose confirmation link expired, 7 days after confirmation_sent_at, is removed (UC-044).
- decided_at, decided_by_id and decision_explanation are set exactly when status is Approved or Rejected; a decided request is never decided again (UC-002 BR-003).
- 12 months after decided_at, contact_email and proposed_supervisor_name of a decided request are removed; activity_name, the dates and the decision remain (OQ-084).

### ACTIVITY

A camp, course or similar period with a bar, run on the platform; the unit to which data and access belong.

| Attribute                    | Description                                                               | Data Type | Length/Precision | Validation Rules                                                                     |
|------------------------------|---------------------------------------------------------------------------|-----------|------------------|--------------------------------------------------------------------------------------|
| id                           | Unique identifier                                                         | Long      | 19               | Primary Key, Sequence                                                                |
| public_id | Random public identifier (UUID v4) used wherever the Activity is named in an address or sent to a device; the id never leaves the server | String | 36 | Not Null, Unique |
| registration_request_id      | Approved request the Activity was created from                            | Long      | 19               | Optional, Unique, Foreign Key (ACTIVITY_REGISTRATION_REQUEST.id)                     |
| name                         | Name of the Activity                                                      | String    | 100              | Not Null                                                                             |
| location                     | Location of the Activity                                                  | String    | 200              | Not Null                                                                             |
| planned_start_date           | Planned first day, a calendar date in time_zone                           | Date      | -                | Not Null                                                                             |
| planned_end_date             | Planned last day, a calendar date in time_zone                            | Date      | -                | Not Null                                                                             |
| time_zone                    | IANA time zone in which the dates are evaluated                           | String    | 50               | Not Null                                                                             |
| status                       | Lifecycle status                                                          | String    | 20               | Not Null, Values: Preparation, Active, Completed, Cancelled, Interrupted, Anonymised |
| bar_session_duration_minutes | Duration of a new Bar Session                                             | Integer   | 10               | Not Null                                                                             |
| multiple_units_allowed       | Whether a Sale may contain several units of one Product                   | Boolean   | 1                | Not Null                                                                             |
| end_of_activity_policy       | How remaining balance is handled                                          | String    | 30               | Not Null, Values: Refund, Encourage Spending                                         |
| stopped_at                   | Time the Activity was cancelled or interrupted                            | DateTime  | -                | Optional                                                                             |
| stopped_by_id                | Staff User who cancelled or interrupted; empty when automatic             | Long      | 19               | Optional, Foreign Key (USER_ACCOUNT.id)                                              |
| stopped_automatically        | Whether the Activity was cancelled automatically because it never started | Boolean   | 1                | Not Null                                                                             |
| anonymisation_date           | Date on which Anonymisation starts, in time_zone                          | Date      | -                | Optional                                                                             |
| extensions_used              | Number of Extensions used                                                 | Integer   | 10               | Not Null, Min: 0, Max: 2                                                             |
| anonymised_at                | Time Anonymisation completed                                              | DateTime  | -                | Optional                                                                             |
| created_at                   | Time the Activity was created                                             | DateTime  | -                | Not Null                                                                             |

#### Constraints

- planned_end_date is on or after planned_start_date.
- bar_session_duration_minutes is 90 for a new Activity; the only check is that it is a whole number of minutes greater than 0 (UC-005 BR-001).
- time_zone is Europe/Brussels for a new Activity and can be changed only while status is Preparation (UC-005 BR-005; C-022).
- multiple_units_allowed is false and end_of_activity_policy is Refund for a new Activity (UC-003 BR-003).
- stopped_at is set exactly when the Activity was Cancelled or Interrupted (also after it became Anonymised); stopped_by_id is empty only when stopped_automatically is true; stopped_automatically is true only for an Activity Cancelled by UC-006 A2.
- anonymisation_date is empty in Preparation and set when the Activity becomes Active or Cancelled: 14 days plus 7 days per Extension after planned_end_date (Active, Completed, or Cancelled automatically), or after the date of stopped_at in time_zone (Cancelled or Interrupted by a person; recalculated on interruption) (UC-037 BR-001). It is therefore known before Extensions and warnings are evaluated (UC-038, UC-039).
- Anonymisation starts only for an Activity in status Completed, Cancelled or Interrupted whose anonymisation_date is today or earlier in time_zone; an Active Activity is never anonymised.
- extensions_used equals the number of EXTENSION rows of the Activity.
- anonymised_at is set exactly when status is Anonymised.

### EXTENSION

A 7-day postponement of the Anonymisation of an Activity.

| Attribute              | Description                            | Data Type | Length/Precision | Validation Rules                        |
|------------------------|----------------------------------------|-----------|------------------|-----------------------------------------|
| id                     | Unique identifier                      | Long      | 19               | Primary Key, Sequence                   |
| activity_id            | Extended Activity                      | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id)     |
| sequence_number        | First or second Extension              | Integer   | 10               | Not Null, Min: 1, Max: 2                |
| extended_by_id         | Supervisor who used the Extension      | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id) |
| extended_at            | Time the Extension was used            | DateTime  | -                | Not Null                                |
| new_anonymisation_date | Anonymisation date after the Extension | Date      | -                | Not Null                                |

#### Constraints

- activity_id and sequence_number are unique together, so an Activity has at most 2 Extensions (UC-038 BR-001).
- An Extension is recorded only while the Activity is Active, Completed, Cancelled or Interrupted, and before its Anonymisation date (UC-038 BR-002).

### RETENTION_WARNING

A record that a retention warning was sent for one Anonymisation date, so that no warning is sent twice.

| Attribute          | Description                                 | Data Type | Length/Precision | Validation Rules                    |
|--------------------|---------------------------------------------|-----------|------------------|-------------------------------------|
| id                 | Unique identifier                           | Long      | 19               | Primary Key, Sequence               |
| activity_id        | Activity the warning concerns               | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id) |
| warning_type       | How many days before the Anonymisation date | String    | 10               | Not Null, Values: 7 Days, 2 Days    |
| anonymisation_date | Anonymisation date the warning announced    | Date      | -                | Not Null                            |
| sent_at            | Time the warning was sent                   | DateTime  | -                | Not Null                            |

#### Constraints

- activity_id, warning_type and anonymisation_date are unique together.
- A 7 Days warning is sent only while the Activity has no Extension (UC-039 BR-002).
- The row is inserted when the in-app warning is added, so that it is never added twice; the email of a warning is due again while the NOTIFICATION of that warning has no email_sent_at, and the next run sends only the email (UC-039 A2).
- Warning moments are counted in calendar days in the Activity's time zone (UC-039 BR-003); a moment that was reached but whose warning was not sent stays due at the next run until the Anonymisation date (UC-039 step 2, A2).

### SCHEDULER_RUN

A record of one time-triggered run, without personal data.

| Attribute       | Description                                    | Data Type | Length/Precision | Validation Rules                                                                                            |
|-----------------|------------------------------------------------|-----------|------------------|-------------------------------------------------------------------------------------------------------------|
| id              | Unique identifier                              | Long      | 19               | Primary Key, Sequence                                                                                       |
| run_type        | Kind of run                                    | String    | 40               | Not Null, Values: Activity Status, Request Cleanup, Audit Log Cleanup, Bar Session Close, Anonymisation Warning, Anonymisation |
| scheduled_for   | Moment the run is due                          | DateTime  | -                | Not Null                                                                                                    |
| status          | State of the run                               | String    | 20               | Not Null, Values: Running, Succeeded, Failed                                                                |
| started_at      | Time the run started                           | DateTime  | -                | Not Null                                                                                                    |
| finished_at     | Time the run finished                          | DateTime  | -                | Optional                                                                                                    |
| processed_count | Number of records the run processed or removed | Integer   | 10               | Not Null                                                                                                    |
| failed_count    | Number of records the run could not process    | Integer   | 10               | Not Null                                                                                                    |

#### Constraints

- run_type and scheduled_for are unique together, so the same run is never started twice.
- finished_at is set exactly when status is Succeeded or Failed.

## Catalogue

### CATEGORY

A named group of related Products in the catalogue of an Activity.

| Attribute      | Description                                                 | Data Type | Length/Precision | Validation Rules                    |
|----------------|-------------------------------------------------------------|-----------|------------------|-------------------------------------|
| id             | Unique identifier                                           | Long      | 19               | Primary Key, Sequence               |
| activity_id    | Activity whose catalogue holds the Category                 | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id) |
| name           | Name of the Category                                        | String    | 50               | Not Null                            |
| active         | Whether the Category and its Products can be shown and sold | Boolean   | 1                | Not Null                            |
| purchase_limit | Units of its Products a Participant may buy per Bar Session | Integer   | 10               | Optional                            |

#### Constraints

- A new Category is active (UC-021).
- purchase_limit is a whole number greater than 0 when set (UC-021 A4).
- A Category that a Sale or an Approval Request refers to through one of its Products is never removed, only set inactive (UC-021 BR-006).

### PRODUCT

A sellable good in a Category.

| Attribute             | Description                                 | Data Type | Length/Precision | Validation Rules                    |
|-----------------------|---------------------------------------------|-----------|------------------|-------------------------------------|
| id                    | Unique identifier                           | Long      | 19               | Primary Key, Sequence               |
| category_id           | Category of the Product                     | Long      | 19               | Not Null, Foreign Key (CATEGORY.id) |
| name                  | Name of the Product                         | String    | 100              | Not Null                            |
| price                 | Current unit price in euro                  | Decimal   | 10,2             | Not Null                            |
| active                | Whether the Product can be sold             | Boolean   | 1                | Not Null                            |
| purchase_limit        | Units a Participant may buy per Bar Session | Integer   | 10               | Optional                            |
| sale_quantity_maximum | Units of the Product allowed in one Sale    | Integer   | 10               | Optional                            |
| minimum_age           | Minimum age of the Age Restriction          | Integer   | 10               | Optional                            |

#### Constraints

- price is 0.00 or more with at most 2 decimals (UC-021 BR-001).
- purchase_limit, sale_quantity_maximum and minimum_age are whole numbers greater than 0 when set (UC-021 A4).
- A Product is shown and sold only while both the Product and its Category are active (UC-021 BR-007).
- A Product that a Sale or an Approval Request refers to is never removed, only set inactive (UC-021 BR-006).
- A changed price applies only to Sales recorded afterwards; a Sale keeps its own unit_price (UC-021 BR-005).

## Participants And Wallets

### FAMILY

A group of Participants of one Activity linked as Family members; it moves no money.

| Attribute   | Description                | Data Type | Length/Precision | Validation Rules                    |
|-------------|----------------------------|-----------|------------------|-------------------------------------|
| id          | Unique identifier          | Long      | 19               | Primary Key, Sequence               |
| activity_id | Activity of the Family     | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id) |
| created_at  | Time the Family was linked | DateTime  | -                | Not Null                            |

#### Constraints

- Every Participant and every Family Wallet linked to the Family belongs to the same Activity as the Family.
- A Family has at least two Participants: it is created with at least two, and when a removal, an erasure or an unlink leaves it with fewer, it is removed in the same operation and its Family Wallet is removed or ends (UC-024 BR-006).

### WALLET

The digital record of real money held for one Participant (Individual Wallet) or shared by Family members (Family Wallet) within one Activity.

| Attribute   | Description                                                          | Data Type | Length/Precision | Validation Rules                     |
|-------------|----------------------------------------------------------------------|-----------|------------------|--------------------------------------|
| id          | Unique identifier                                                    | Long      | 19               | Primary Key, Sequence                |
| activity_id | Activity of the Wallet                                               | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id)  |
| wallet_type | Kind of Wallet                                                       | String    | 20               | Not Null, Values: Individual, Family |
| family_id   | Family whose members share a Family Wallet; a Family has at most one Family Wallet (OQ-087) | Long | 19 | Optional, Unique, Foreign Key (FAMILY.id) |
| name        | Name of a Family Wallet                                              | String    | 100              | Optional                             |
| balance     | Cached balance in euro, derived from the Wallet's financial entries | Decimal   | 10,2             | Not Null                             |
| created_at  | Time the Wallet was created                                          | DateTime  | -                | Not Null                             |

#### Constraints

- A Family Wallet has a name, and family_id until it ends; an Individual Wallet has neither.
- A Family Wallet has ended when a FAMILY_WALLET_TRANSFER refers to it as family_wallet_id; an ended Family Wallet keeps balance 0.00, has no FAMILY_WALLET_MEMBERSHIP and no open Reservation, receives no new Top-up, Sale payment, Refund or Reservation, and is not listed among the Family Wallets (UC-024 BR-006).
- An Individual Wallet is referenced by exactly one PARTICIPANT.individual_wallet_id of the same Activity and never has a FAMILY_WALLET_MEMBERSHIP.
- A Family Wallet that has not ended has at least one FAMILY_WALLET_MEMBERSHIP: it is created together with the memberships of at least two Participants, keeps them while at least one stays linked, ends when its Family dissolves (UC-024 BR-006), and is removed only with balance 0.00, no open Reservation and no financial entry; a released Reservation on it then keeps its amount and its wallet_id is emptied (UC-024 BR-002).
- When a Participant linked to a Family Wallet is removed or erased, a Family Wallet that stays with other Participants, and a Family Wallet that ends, is renamed "Gezinsportemonnee <n>", with n a number that makes the name unique among the Family Wallets of the Activity; a Supervisor may rename it afterwards (UC-023 BR-003, UC-024 A10).
- A Wallet's financial entries are its TOP_UP, SALE_PAYMENT, REFUND, CORRECTION_PAYMENT and FAMILY_WALLET_TRANSFER rows; Reservations are named separately (UC-024 BR-002).
- Every Wallet starts with balance 0.00; balance always equals the sum given in "Wallet Balance And Money".

### PARTICIPANT

A person taking part in one Activity, without a User Account.

| Attribute            | Description                               | Data Type | Length/Precision | Validation Rules                          |
|----------------------|-------------------------------------------|-----------|------------------|-------------------------------------------|
| id                   | Unique identifier                         | Long      | 19               | Primary Key, Sequence                     |
| public_id | Random public identifier (UUID v4) used wherever the Participant is named in an address or sent to a device; the id never leaves the server; replaced by a new value when the Participant is anonymised | String | 36 | Not Null, Unique |
| activity_id          | Activity the Participant takes part in    | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id)       |
| first_name           | First name                                | String    | 100              | Not Null                                  |
| surname              | Surname                                   | String    | 100              | Not Null                                  |
| date_of_birth        | Date of birth; empty only after an import | Date      | -                | Optional                                  |
| individual_wallet_id | Individual Wallet of the Participant      | Long      | 19               | Not Null, Unique, Foreign Key (WALLET.id) |
| family_id            | Family the Participant is linked to       | Long      | 19               | Optional, Foreign Key (FAMILY.id)         |
| created_at           | Time the Participant was added            | DateTime  | -                | Not Null                                  |

#### Constraints

- No exact duplicate: activity_id, first_name and surname ignoring upper and lower case, and date_of_birth are unique together where date_of_birth is set (UC-022 BR-003).
- date_of_birth is not after today; it is empty only for a Participant created by an import (UC-023 BR-001), and such a Participant cannot buy (UC-023 BR-002); a change never empties a set date_of_birth (UC-023 BR-001).
- A Participant is stored no earlier than 14 days before planned_start_date of its Activity (C-016).
- individual_wallet_id refers to a Wallet of type Individual of the same Activity; Participant and Individual Wallet are created in one operation.
- A Participant is linked to a Family only while it is a member of no other Family (UC-023 A12).
- family_id, which allows at most one Family per Participant, cannot be emptied while the Participant has a FAMILY_WALLET_MEMBERSHIP (UC-023 BR-005).

### FAMILY_WALLET_MEMBERSHIP

The link of a Participant to the Family Wallet they share, separate from the Family relationship itself.

| Attribute      | Description                           | Data Type | Length/Precision | Validation Rules                               |
|----------------|---------------------------------------|-----------|------------------|------------------------------------------------|
| id             | Unique identifier                     | Long      | 19               | Primary Key, Sequence                          |
| wallet_id      | Family Wallet that is shared          | Long      | 19               | Not Null, Foreign Key (WALLET.id)              |
| participant_id | Participant who shares it             | Long      | 19               | Not Null, Unique, Foreign Key (PARTICIPANT.id) |
| linked_at      | Time the Participant was linked       | DateTime  | -                | Not Null                                       |
| linked_by_id   | Supervisor who linked the Participant | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id)        |

#### Constraints

- A Participant has at most one membership (participant_id is unique), so it is linked to at most one Family Wallet (UC-024 BR-001).
- wallet_id refers to a Wallet of type Family, and the Participant's family_id equals the Wallet's family_id (UC-024 BR-003).
- A membership is not removed while its Participant has a Waiting Approval Request with an open Reservation on the Family Wallet (UC-024 BR-005).
- The last membership of a Family Wallet is removed only together with the Family Wallet, and only while it has balance 0.00, no open Reservation and no financial entry; a released Reservation does not block it (UC-024 BR-002). When the Family dissolves, the membership of the remaining Participant is removed and the Family Wallet ends, also with a balance or financial entries, but never with an open Reservation (UC-024 BR-006).

## Bar And Money

### BAR_SESSION

A period of bar operation within an Activity, the period of a Purchase Limit.

| Attribute        | Description                                      | Data Type | Length/Precision | Validation Rules                    |
|------------------|--------------------------------------------------|-----------|------------------|-------------------------------------|
| id               | Unique identifier                                | Long      | 19               | Primary Key, Sequence               |
| activity_id      | Activity of the Bar Session                      | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id) |
| started_at       | Time of its first Sale or first Approval Request | DateTime  | -                | Not Null                            |
| duration_minutes | Duration the Bar Session started with            | Integer   | 10               | Not Null                            |
| closed_at        | Time the Bar Session was closed                  | DateTime  | -                | Optional                            |

#### Constraints

- An Activity has at most one Bar Session without closed_at (unique on activity_id where closed_at is empty).
- A Bar Session is created only by the first Sale or first Approval Request while none is open, in the same operation (UC-028 BR-007, UC-030 BR-007).
- duration_minutes is copied from the Activity at start; a later change of the Activity setting does not change it (UC-005 BR-002).
- The Bar Session is due to close at started_at plus duration_minutes; closed_at is that moment or later.

### TOP_UP

Real money received and verified by a Supervisor, added as balance to a Wallet.

| Attribute      | Description                                                                        | Data Type | Length/Precision | Validation Rules                        |
|----------------|------------------------------------------------------------------------------------|-----------|------------------|-----------------------------------------|
| id             | Unique identifier                                                                  | Long      | 19               | Primary Key, Sequence                   |
| activity_id    | Activity of the Top-up                                                             | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id)     |
| wallet_id      | Wallet that received the money; empty after removal or erasure of its Participant | Long      | 19               | Optional, Foreign Key (WALLET.id)       |
| amount         | Amount received in euro                                                            | Decimal   | 10,2             | Not Null                                |
| note           | Optional note                                                                      | String    | 500              | Optional                                |
| recorded_at    | Time the Top-up was recorded                                                       | DateTime  | -                | Not Null                                |
| recorded_by_id | Supervisor who recorded it                                                         | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id) |

#### Constraints

- amount is greater than 0.00 and at most 99,999,999.99, with at most 2 decimals, and the Wallet balance after the Top-up is at most 99,999,999.99 (UC-025 BR-003).
- note has at most 500 characters (UC-025 BR-002).
- A Top-up is recorded only while its Activity is Active (UC-025 BR-001).

### SALE

The recorded purchase of Products by a Participant, paid from one or two Wallets.

| Attribute           | Description                                                             | Data Type | Length/Precision | Validation Rules                                    |
|---------------------|-------------------------------------------------------------------------|-----------|------------------|-----------------------------------------------------|
| id                  | Unique identifier                                                       | Long      | 19               | Primary Key, Sequence                               |
| activity_id         | Activity of the Sale                                                    | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id)                 |
| bar_session_id      | Bar Session in which the Sale was recorded                              | Long      | 19               | Not Null, Foreign Key (BAR_SESSION.id)              |
| participant_id      | Participant who bought; empty after removal or erasure                  | Long      | 19               | Optional, Foreign Key (PARTICIPANT.id)              |
| participant_age     | Age of the Participant on the date of the Sale                          | Integer   | 10               | Not Null                                            |
| approval_request_id | Approval Request the Sale completes                                     | Long      | 19               | Optional, Unique, Foreign Key (APPROVAL_REQUEST.id) |
| total               | Total of the Sale in euro                                               | Decimal   | 10,2             | Not Null                                            |
| recorded_at         | Time the Sale was recorded                                              | DateTime  | -                | Not Null                                            |
| recorded_by_id      | Staff User who recorded it; the creating Member for an approved request | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id)             |

#### Constraints

- total equals the sum of line_total of its SALE_LINE rows and the sum of amount of its SALE_PAYMENT rows.
- A Sale is recorded only while its Activity is Active, its Participant has a date of birth and the Available Balance of its Participant's Individual Wallet is 0.00 or more (UC-028 BR-005, BR-008; UC-023 BR-002).
- participant_age is calculated from the date of birth and the date of recorded_at in the Activity's time zone (UC-028 BR-002).
- The deciding Supervisor of a Sale from an approved request is APPROVAL_REQUEST.decided_by_id (UC-031 BR-005).

### SALE_LINE

One Product with its quantity and unit price in a Sale.

| Attribute  | Description                                               | Data Type | Length/Precision | Validation Rules                   |
|------------|-----------------------------------------------------------|-----------|------------------|------------------------------------|
| id         | Unique identifier                                         | Long      | 19               | Primary Key, Sequence              |
| sale_id    | Sale the line belongs to                                  | Long      | 19               | Not Null, Foreign Key (SALE.id)    |
| product_id | Product sold                                              | Long      | 19               | Not Null, Foreign Key (PRODUCT.id) |
| quantity   | Units sold                                                | Integer   | 10               | Not Null                           |
| unit_price | Unit price at the time of the Sale                        | Decimal   | 10,2             | Not Null                           |
| line_total | quantity times unit_price                                 | Decimal   | 10,2             | Not Null                           |
| exception  | Whether the units were sold through an approved Exception | Boolean   | 1                | Not Null                           |

#### Constraints

- sale_id and product_id are unique together.
- quantity is at least 1 and not more than the Sale Quantity Maximum of the Product, or 1 when the Activity does not allow multiple units and the Product sets none (UC-021 BR-004, UC-005 BR-004).
- line_total equals quantity times unit_price.
- exception is true exactly for the line of a Sale that completes an Approval Request.

### SALE_PAYMENT

The amount one Wallet paid for a Sale.

| Attribute | Description                                      | Data Type | Length/Precision | Validation Rules                  |
|-----------|--------------------------------------------------|-----------|------------------|-----------------------------------|
| id        | Unique identifier                                | Long      | 19               | Primary Key, Sequence             |
| sale_id   | Sale that was paid                               | Long      | 19               | Not Null, Foreign Key (SALE.id)   |
| wallet_id | Wallet that paid; empty after removal or erasure | Long      | 19               | Optional, Foreign Key (WALLET.id) |
| amount    | Amount taken from the Wallet in euro             | Decimal   | 10,2             | Not Null                          |

#### Constraints

- amount is greater than 0.00; a Sale with total 0.00 has no payment.
- A Sale has at most two payments: one from the Participant's Individual Wallet and, after explicit confirmation, one from the Participant's Family Wallet for the remainder, used only after the whole Available Balance of the Individual Wallet (UC-028 BR-006).
- sale_id and wallet_id are unique together while wallet_id is set.

### APPROVAL_REQUEST

A blocked Product of a Sale submitted to a Supervisor for a decision; when approved, it is an Exception.

| Attribute       | Description                                                                           | Data Type | Length/Precision | Validation Rules                                         |
|-----------------|---------------------------------------------------------------------------------------|-----------|------------------|----------------------------------------------------------|
| id              | Unique identifier                                                                     | Long      | 19               | Primary Key, Sequence                                    |
| activity_id     | Activity of the request                                                               | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id)                      |
| bar_session_id  | Bar Session in which the request was created                                          | Long      | 19               | Not Null, Foreign Key (BAR_SESSION.id)                   |
| participant_id  | Participant who wants the Product; empty after removal or erasure                     | Long      | 19               | Optional, Foreign Key (PARTICIPANT.id)                   |
| product_id      | Blocked Product                                                                       | Long      | 19               | Not Null, Foreign Key (PRODUCT.id)                       |
| quantity        | Units requested                                                                       | Integer   | 10               | Not Null                                                 |
| applicable_rule | Purchase Rule that blocks the Product                                                 | String    | 20               | Not Null, Values: Purchase Limit, Age Restriction        |
| amount          | Amount of the request in euro                                                         | Decimal   | 10,2             | Not Null                                                 |
| explanation     | Optional explanation of the Member                                                    | String    | 500              | Optional                                                 |
| status          | State of the request                                                                  | String    | 20               | Not Null, Values: Waiting, Approved, Rejected, Cancelled |
| created_at      | Time the request was created                                                          | DateTime  | -                | Not Null                                                 |
| created_by_id   | Member who created it                                                                 | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id)                  |
| decided_at      | Time of the decision, cancellation or automatic rejection                             | DateTime  | -                | Optional                                                 |
| decided_by_id   | Supervisor who decided or tried to approve, or Staff User who cancelled; empty when rejected by a Bar Session close or the Activity end | Long      | 19               | Optional, Foreign Key (USER_ACCOUNT.id)                  |
| decision_reason | Reason of the approval or rejection; a system reason is shown in Dutch (C-012)         | String    | 500              | Optional                                                 |

#### Constraints

- At most one request per participant_id and product_id has status Waiting (unique where status is Waiting) (UC-030 BR-003).
- quantity is at least 1 and amount is 0.00 or more.
- A request is created only while its Activity is Active and the Available Balance of its Participant's Individual Wallet is 0.00 or more, and its Reservations cover amount (UC-030 step 5, A4, A5).
- decided_at is set exactly when status is not Waiting; decision_reason is set when status is Approved or Rejected (UC-031 BR-001).
- When the Participant is removed or erased, explanation and decision_reason are replaced by a neutral text, so that a set reason stays set (UC-023 A3).
- A request is approved only while the Participant's Individual Wallet is not negative; otherwise it is rejected (UC-031 A5).
- An Approved request has exactly one SALE with this approval_request_id, completed from its Reservations, whose total equals amount (UC-031 step 5).

### RESERVATION

An amount set aside in a Wallet for a waiting Approval Request.

| Attribute           | Description                                                 | Data Type | Length/Precision | Validation Rules                            |
|---------------------|-------------------------------------------------------------|-----------|------------------|---------------------------------------------|
| id                  | Unique identifier                                           | Long      | 19               | Primary Key, Sequence                       |
| approval_request_id | Approval Request the amount is reserved for                 | Long      | 19               | Not Null, Foreign Key (APPROVAL_REQUEST.id) |
| wallet_id           | Wallet in which the amount is reserved; empty after removal | Long      | 19               | Optional, Foreign Key (WALLET.id)           |
| amount              | Reserved amount in euro                                     | Decimal   | 10,2             | Not Null                                    |
| released_at         | Time the Reservation was released or became a Sale          | DateTime  | -                | Optional                                    |

#### Constraints

- approval_request_id and wallet_id are unique together; an Approval Request has at most two Reservations, on the Individual Wallet and, after explicit confirmation, on the Family Wallet (UC-030 A2).
- amount is greater than 0.00, and the amounts of an Approval Request's Reservations add up to its amount; a request of 0.00 has no Reservation.
- An open Reservation on a Family Wallet exists only while the Participant has a FAMILY_WALLET_MEMBERSHIP of that Wallet (UC-024 BR-005); a released Reservation stays when the membership or the Family Wallet is removed.
- A Reservation is open while released_at is empty, which is exactly while its Approval Request is Waiting; it is released in the same operation that approves, rejects or cancels the request.

### REFUND

An administrative record that money from a Wallet was returned to a Participant or Family.

| Attribute      | Description                                                | Data Type | Length/Precision | Validation Rules                        |
|----------------|------------------------------------------------------------|-----------|------------------|-----------------------------------------|
| id             | Unique identifier                                          | Long      | 19               | Primary Key, Sequence                   |
| activity_id    | Activity of the Refund                                     | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id)     |
| wallet_id      | Wallet the money came from; empty after removal or erasure | Long      | 19               | Optional, Foreign Key (WALLET.id)       |
| amount         | Amount returned in euro                                    | Decimal   | 10,2             | Not Null                                |
| note           | Optional note                                              | String    | 500              | Optional                                |
| recorded_at    | Time the Refund was recorded                               | DateTime  | -                | Not Null                                |
| recorded_by_id | Supervisor who recorded it                                 | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id) |

#### Constraints

- amount is greater than 0.00 and not more than the Available Balance of the Wallet when recorded (UC-034 BR-001).
- A Refund is recorded only while its Activity is Active, Completed, Cancelled or Interrupted (UC-034 BR-002).
- A Refund is never changed; it is only reversed in full, once, by a CORRECTION (UC-034 BR-004).

### CORRECTION

A financial entry that cancels, reverses or reduces an earlier Top-up or Sale, or fully reverses a Refund, with a mandatory explanation.

| Attribute        | Description                              | Data Type | Length/Precision | Validation Rules                                                                                     |
|------------------|------------------------------------------|-----------|------------------|------------------------------------------------------------------------------------------------------|
| id               | Unique identifier                        | Long      | 19               | Primary Key, Sequence                                                                                |
| activity_id      | Activity of the Correction               | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id)                                                                  |
| correction_type  | Kind of Correction                       | String    | 30               | Not Null, Values: Top-up Reversal, Top-up Amount, Sale Cancellation, Sale Reduction, Refund Reversal |
| top_up_id        | Corrected Top-up                         | Long      | 19               | Optional, Foreign Key (TOP_UP.id)                                                                    |
| sale_id          | Corrected Sale                           | Long      | 19               | Optional, Foreign Key (SALE.id)                                                                      |
| refund_id        | Reversed Refund                          | Long      | 19               | Optional, Unique, Foreign Key (REFUND.id)                                                            |
| corrected_amount | New amount of a corrected Top-up in euro | Decimal   | 10,2             | Optional                                                                                             |
| explanation      | Mandatory explanation                    | String    | 500              | Not Null                                                                                             |
| recorded_at      | Time the Correction was recorded         | DateTime  | -                | Not Null                                                                                             |
| recorded_by_id   | Supervisor who recorded it               | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id)                                                              |

#### Constraints

- Exactly one of top_up_id, sale_id and refund_id is set, matching correction_type: every Correction refers to the original entry.
- corrected_amount is set only for Top-up Amount, and then is greater than 0.00 with at most 2 decimals (UC-026 BR-006).
- A Top-up can be corrected more than once; each Top-up Amount Correction states the new amount compared to the amount after the previous Correction of that Top-up (OQ-086).
- A Sale Reduction has at least one CORRECTION_LINE; the other types have none.
- When the Participant of the corrected entry is removed or erased, or a Correction on its Family Wallet was confirmed as referring to that Participant (UC-023 BR-008), explanation is replaced by a neutral text, so that it stays set (UC-023 A3).
- A Correction is recorded only while its Activity is Active, Completed, Cancelled or Interrupted (UC-026 BR-004).

### CORRECTION_LINE

The reduction of one Sale line by a Sale Reduction.

| Attribute        | Description                      | Data Type | Length/Precision | Validation Rules                      |
|------------------|----------------------------------|-----------|------------------|---------------------------------------|
| id               | Unique identifier                | Long      | 19               | Primary Key, Sequence                 |
| correction_id    | Correction that reduces the line | Long      | 19               | Not Null, Foreign Key (CORRECTION.id) |
| sale_line_id     | Reduced Sale line                | Long      | 19               | Not Null, Foreign Key (SALE_LINE.id)  |
| quantity_reduced | Units taken off the line         | Integer   | 10               | Not Null                              |

#### Constraints

- quantity_reduced is at least 1, and all reductions of a line together never exceed its quantity, so the corrected quantity stays between 0 and the current quantity (UC-026 BR-006).
- The SALE_LINE belongs to the Sale the Correction refers to.

### CORRECTION_PAYMENT

The amount a Correction returns to or takes from one Wallet.

| Attribute     | Description                                                  | Data Type | Length/Precision | Validation Rules                      |
|---------------|--------------------------------------------------------------|-----------|------------------|---------------------------------------|
| id            | Unique identifier                                            | Long      | 19               | Primary Key, Sequence                 |
| correction_id | Correction that changes the balance                          | Long      | 19               | Not Null, Foreign Key (CORRECTION.id) |
| wallet_id     | Wallet whose balance changes; empty after removal or erasure | Long      | 19               | Optional, Foreign Key (WALLET.id)     |
| amount        | Change of the balance in euro; negative takes money          | Decimal   | 10,2             | Not Null                              |

#### Constraints

- amount is not 0.00; correction_id and wallet_id are unique together while wallet_id is set.
- Only a Top-up Reversal or a lower Top-up Amount takes money (negative amount); every other Correction returns money (positive amount).
- Which Wallet gets which amount follows "Financial Invariants".

### FAMILY_WALLET_TRANSFER

The record that takes the whole balance of a Family Wallet that ends when its Family dissolves to the Individual Wallet of the remaining Participant (UC-024 BR-006).

| Attribute            | Description                                                                         | Data Type | Length/Precision | Validation Rules                            |
|----------------------|-------------------------------------------------------------------------------------|-----------|------------------|---------------------------------------------|
| id                   | Unique identifier                                                                   | Long      | 19               | Primary Key, Sequence                       |
| activity_id          | Activity of the Family Wallet Transfer                                              | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id)         |
| family_wallet_id     | Family Wallet that ended                                                            | Long      | 19               | Not Null, Unique, Foreign Key (WALLET.id)   |
| individual_wallet_id | Individual Wallet that takes over the balance; empty after removal or erasure       | Long      | 19               | Optional, Foreign Key (WALLET.id)           |
| amount               | Balance of the Family Wallet when it ended, in euro; may be 0.00 or negative        | Decimal   | 10,2             | Not Null                                    |
| recorded_at          | Time the Family dissolved                                                           | DateTime  | -                | Not Null                                    |
| recorded_by_id       | Supervisor or Platform Host whose removal, erasure or unlink dissolved the Family   | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id)     |

#### Constraints

- family_wallet_id refers to a Wallet of type Family and individual_wallet_id to the Individual Wallet of the Participant who remained in the Family, both of the same Activity.
- amount equals the balance of the Family Wallet just before it ended; the transfer, the end of the Family Wallet and the removal of the Family are one operation under the lock of both Wallets, and leave the Family Wallet with balance 0.00 (UC-024 BR-006).
- A Family Wallet Transfer moves no money into or out of the totals of the Activity.
- It is never updated or deleted before Anonymisation; the only permitted change is emptying individual_wallet_id when the Participant of that Individual Wallet is removed or erased (NFR-017).
- A Correction that returns money to or takes money from an ended Family Wallet changes the Individual Wallet in individual_wallet_id instead, so that the ended Family Wallet keeps balance 0.00 (UC-024 BR-006).

## Aggregated Results

### ACTIVITY_TOTAL

The general totals of an Activity, stored before its personal data is removed.

| Attribute         | Description                          | Data Type | Length/Precision | Validation Rules                            |
|-------------------|--------------------------------------|-----------|------------------|---------------------------------------------|
| id                | Unique identifier                    | Long      | 19               | Primary Key, Sequence                       |
| activity_id       | Activity the totals belong to        | Long      | 19               | Not Null, Unique, Foreign Key (ACTIVITY.id) |
| total_top_ups     | Sum of all Top-ups after Corrections | Decimal   | 10,2             | Not Null                                    |
| total_sales       | Sum of all Sales after Corrections   | Decimal   | 10,2             | Not Null                                    |
| total_refunds     | Sum of all Refunds after Corrections | Decimal   | 10,2             | Not Null                                    |
| remaining_balance | Sum of all Wallet balances           | Decimal   | 10,2             | Not Null                                    |
| calculated_at     | Time the totals were stored          | DateTime  | -                | Not Null                                    |

### PRODUCT_STATISTIC

Units and revenue of one Product of an Anonymised Activity, without any link to a person.

| Attribute   | Description                       | Data Type | Length/Precision | Validation Rules                    |
|-------------|-----------------------------------|-----------|------------------|-------------------------------------|
| id          | Unique identifier                 | Long      | 19               | Primary Key, Sequence               |
| activity_id | Activity the statistic belongs to | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id) |
| product_id  | Product the statistic describes   | Long      | 19               | Not Null, Foreign Key (PRODUCT.id)  |
| units_sold  | Units sold after Corrections      | Integer   | 10               | Not Null                            |
| revenue     | Revenue after Corrections in euro | Decimal   | 10,2             | Not Null                            |

#### Constraints

- activity_id and product_id are unique together, and the Product belongs to the Activity.

### AGE_BAND_TREND

Units of one Product sold in one Age Band of an Anonymised Activity.

| Attribute   | Description                                  | Data Type | Length/Precision | Validation Rules                                                                                   |
|-------------|----------------------------------------------|-----------|------------------|----------------------------------------------------------------------------------------------------|
| id          | Unique identifier                            | Long      | 19               | Primary Key, Sequence                                                                              |
| activity_id | Activity the trend belongs to                | Long      | 19               | Not Null, Foreign Key (ACTIVITY.id)                                                                |
| product_id  | Product the trend describes                  | Long      | 19               | Not Null, Foreign Key (PRODUCT.id)                                                                 |
| age_band    | Age Band by age on the date of each Sale     | String    | 20               | Not Null, Values: Under 3, 3 To Under 6, 6 To Under 9, 9 To Under 12, 12 To Under 16, 16 And Older |
| units_sold  | Units sold in the Age Band after Corrections | Integer   | 10               | Not Null                                                                                           |

#### Constraints

- activity_id, product_id and age_band are unique together, and the Product belongs to the Activity.
- A trend is stored only for an Age Band with Sales to at least 10 distinct Participants (the Minimum Group Size); the count itself is not stored (UC-037 BR-003).
- Sales of a removed Participant count in the trend, but the removed Participant does not count as a distinct Participant toward the Minimum Group Size (OQ-083).

## Privacy Support

### ERASURE_EXCLUSION

A marker that a record was erased, so that a restored backup never brings it back; it holds no personal data.

| Attribute         | Description                             | Data Type | Length/Precision | Validation Rules                            |
|-------------------|-----------------------------------------|-----------|------------------|---------------------------------------------|
| id                | Unique identifier                       | Long      | 19               | Primary Key, Sequence                       |
| record_type       | Kind of erased record                   | String    | 20               | Not Null, Values: Participant, User Account |
| record_id         | Identifier the erased record had        | Long      | 19               | Not Null                                    |
| request_reference | Reference of the Erasure Request        | String    | 100              | Not Null                                    |
| erased_at         | Time of the erasure                     | DateTime  | -                | Not Null                                    |
| erased_by_id      | Platform Host who processed the request | Long      | 19               | Not Null, Foreign Key (USER_ACCOUNT.id)     |

#### Constraints

- record_type and record_id are unique together.
- An entry is kept at least as long as the longest backup retention, so that every restore can apply it (UC-041 step 6, NFR-020).

## Traceability

**Core** entities contain the business data of the use cases. **Supporting** records exist so that the platform can run,
audit or prove a rule; no business decision is taken on them alone. **Derived** records are calculated from core data.

| Entity                        | Kind       | Requirements                                                                            | Use cases                                                                              |
|-------------------------------|------------|-----------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------|
| USER_ACCOUNT                  | Core       | FR-009, FR-018, FR-019, FR-025, FR-026, FR-028, FR-029, FR-111, FR-113, FR-114, C-018   | UC-004, UC-008, UC-009, UC-010, UC-011, UC-013, UC-014, UC-015, UC-016, UC-041, UC-042, UC-048 |
| SIGN_IN_METHOD                | Core       | FR-019, FR-020, FR-021, FR-022, FR-120, NFR-012, NFR-013, NFR-014                       | UC-010, UC-011, UC-012, UC-013, UC-014, UC-042, UC-046, UC-048, UC-050                        |
| KNOWN_DEVICE                  | Supporting | FR-024                                                                                  | UC-010, UC-011, UC-042                                                                         |
| PASSWORD_SIGN_IN_FAILURE      | Supporting | NFR-014                                                                                 | UC-011                                                                                 |
| PASSWORD_SIGN_IN_BLOCK        | Supporting | NFR-014                                                                                 | UC-011                                                                                 |
| INVITATION                    | Supporting | FR-018, FR-019, FR-036, FR-112, FR-114                                                  | UC-004, UC-008, UC-009, UC-010, UC-014, UC-043                                         |
| PASSWORD_RESET                | Supporting | FR-023                                                                                  | UC-012                                                                                 |
| EMAIL_CHANGE_REQUEST          | Supporting | FR-124                                                                                  | UC-048                                                                                 |
| ACTIVITY_ROLE                 | Core       | FR-009, FR-010, FR-025, FR-027, FR-028, FR-033, FR-035, FR-037, FR-105, FR-115, NFR-015 | UC-004, UC-007, UC-008, UC-010, UC-011, UC-013, UC-015, UC-016, UC-019, UC-020, UC-041, UC-042 |
| PENDING_ASSIGNMENT            | Core       | FR-009, FR-035, FR-036, FR-113, FR-114, NFR-016, NFR-021                                | UC-004, UC-008, UC-010, UC-011, UC-013, UC-014, UC-019, UC-020, UC-041, UC-042, UC-043 |
| NOTIFICATION                  | Supporting | FR-007, FR-030, FR-075, FR-078, FR-092, FR-093, FR-094, FR-098, FR-100, FR-101, FR-113, NFR-009, NFR-015 | UC-002, UC-004, UC-006, UC-007, UC-008, UC-011, UC-013, UC-015, UC-019, UC-020, UC-029, UC-030, UC-031, UC-033, UC-037, UC-038, UC-039, UC-040, UC-041, UC-042, UC-043 |
| SECURITY_AUDIT_LOG_ENTRY      | Supporting | NFR-021, FR-018, FR-023, FR-025, FR-103, FR-111                                         | UC-004, UC-008, UC-009, UC-010, UC-011, UC-012, UC-013, UC-014, UC-015, UC-019, UC-020, UC-041, UC-042, UC-046, UC-048, UC-052 |
| ACTIVITY_REGISTRATION_REQUEST | Core       | FR-001 to FR-007, FR-104, FR-116                                                        | UC-001, UC-002, UC-044                                                                 |
| ACTIVITY                      | Core       | FR-008, FR-010 to FR-016, FR-089, FR-090, FR-102, FR-106, FR-107, FR-117, C-022         | UC-002, UC-003, UC-005, UC-006, UC-007, UC-016, UC-037, UC-038, UC-039                                 |
| EXTENSION                     | Core       | FR-091, FR-093, FR-094                                                                  | UC-038                                                                                 |
| RETENTION_WARNING             | Supporting | FR-092, NFR-019                                                                         | UC-039                                                                                 |
| SCHEDULER_RUN                 | Supporting | FR-100, FR-116, NFR-019                                                                 | UC-006, UC-029, UC-037, UC-039, UC-044, UC-052                                         |
| CATEGORY                      | Core       | FR-038, FR-040, FR-061, FR-118                                                          | UC-021, UC-028                                                                         |
| PRODUCT                       | Core       | FR-039, FR-041 to FR-045, FR-061                                                        | UC-021, UC-028, UC-030, UC-031                                                         |
| FAMILY                        | Core       | FR-054, FR-109                                                                          | UC-023, UC-024                                                                         |
| WALLET                        | Core       | FR-053, FR-054, FR-055, FR-058, FR-060, FR-087, FR-110                                  | UC-022 to UC-028, UC-030, UC-034, UC-035                                               |
| PARTICIPANT                   | Core       | FR-046 to FR-052, FR-059, FR-108, C-016, C-019                                          | UC-022, UC-023, UC-028, UC-041                                                         |
| FAMILY_WALLET_MEMBERSHIP      | Core       | FR-054, FR-055, FR-065                                                                  | UC-023, UC-024, UC-028, UC-030                                                         |
| BAR_SESSION                   | Supporting | FR-012, FR-067, FR-068, FR-079, FR-082                                                  | UC-028, UC-029, UC-030, UC-031, UC-032                                                 |
| TOP_UP                        | Core       | FR-056, FR-057, NFR-017                                                                 | UC-025, UC-026, UC-027                                                                 |
| SALE                          | Core       | FR-062 to FR-066, FR-069, FR-070, FR-071, NFR-017                                       | UC-026, UC-027, UC-028, UC-031                                                         |
| SALE_LINE                     | Core       | FR-045, FR-062, FR-069, FR-070                                                          | UC-026, UC-028, UC-031                                                                 |
| SALE_PAYMENT                  | Core       | FR-065, FR-070, NFR-018                                                                 | UC-026, UC-028, UC-031                                                                 |
| APPROVAL_REQUEST              | Core       | FR-072, FR-074 to FR-084                                                                | UC-006, UC-007, UC-029, UC-030, UC-031, UC-032, UC-033                                 |
| RESERVATION                   | Core       | FR-073, FR-082, FR-083, NFR-018                                                         | UC-029, UC-030, UC-031, UC-033                                                         |
| REFUND                        | Core       | FR-085, FR-086, FR-087                                                                  | UC-026, UC-027, UC-034, UC-035                                                         |
| CORRECTION                    | Core       | FR-057, FR-070, FR-086, NFR-017                                                         | UC-026, UC-027                                                                         |
| CORRECTION_LINE               | Core       | FR-070                                                                                  | UC-026                                                                                 |
| CORRECTION_PAYMENT            | Core       | FR-057, FR-070, FR-086                                                                  | UC-026                                                                                 |
| FAMILY_WALLET_TRANSFER        | Core       | FR-054, FR-055, FR-108, FR-109, NFR-017                                                 | UC-023, UC-024, UC-041                                                                 |
| ACTIVITY_TOTAL                | Derived    | FR-095                                                                                  | UC-037                                                                                 |
| PRODUCT_STATISTIC             | Derived    | FR-095                                                                                  | UC-037                                                                                 |
| AGE_BAND_TREND                | Derived    | FR-096                                                                                  | UC-037                                                                                 |
| ERASURE_EXCLUSION             | Supporting | FR-103, NFR-020, NFR-024                                                                | UC-041                                                                                 |

## Ownership And Lifecycle

Every entity has the surrogate `id` primary key of its table; foreign keys, optionality and unique keys are in the
attribute tables and Constraints, and cardinality is in the diagram. The owner is the record whose removal or
anonymisation decides the entity's end.

| Entity                                            | Owner                     | Created by                                      | Ends                                                                                     |
|---------------------------------------------------|---------------------------|-------------------------------------------------|------------------------------------------------------------------------------------------|
| USER_ACCOUNT                                      | Platform                  | UC-009; UC-004, UC-008 for a new address        | Becomes Deleted, an anonymous record, through UC-042 or UC-041                           |
| SIGN_IN_METHOD                                    | USER_ACCOUNT              | UC-010, UC-048                                  | Disabled with the account (UC-013); removed on deletion                                  |
| KNOWN_DEVICE                                      | USER_ACCOUNT              | UC-010, UC-011                                  | Removed on deletion                                                                      |
| PASSWORD_SIGN_IN_FAILURE                          | Platform                  | UC-011                                          | Removed after 15 minutes, at a block, or at a successful sign-in                         |
| PASSWORD_SIGN_IN_BLOCK                            | Platform                  | UC-011                                          | Removed when blocked_until has passed                                                    |
| INVITATION                                        | USER_ACCOUNT              | UC-009, UC-004, UC-008, UC-014, UC-043          | Used, invalidated or expired; removed on deletion                                        |
| PASSWORD_RESET                                    | USER_ACCOUNT              | UC-012                                          | Used or expired; removed on deletion                                                     |
| EMAIL_CHANGE_REQUEST                              | USER_ACCOUNT              | UC-048                                          | Used, expired or replaced by a new request; removed on deletion                          |
| ACTIVITY_ROLE                                     | ACTIVITY and USER_ACCOUNT | UC-004, UC-019, claim of a Pending Assignment   | UC-015, UC-020, replacement in UC-004, disabling, deletion                               |
| PENDING_ASSIGNMENT                                | ACTIVITY                  | UC-004, UC-008                                  | Claimed (UC-010, UC-011, UC-004 A8) or withdrawn (UC-020 A2, UC-013 step 4); removed on deletion of the matching account (UC-042, UC-041), and when never claimed at Anonymisation (UC-037) |
| NOTIFICATION                                      | USER_ACCOUNT              | The use case that notifies                      | Hidden on role loss (UC-004 BR-003, UC-013, UC-015, UC-020, UC-040 BR-007); open Platform-Level copies handed on first; removed on deletion of its recipient (UC-042, UC-041) or with its Approval Request |
| SECURITY_AUDIT_LOG_ENTRY                          | Platform                  | Every audited event                             | Removed by UC-052 12 months after its event                                              |
| ACTIVITY_REGISTRATION_REQUEST                     | Platform                  | UC-001                                          | Removed by UC-044 when unconfirmed and expired; otherwise kept (Open point 2)            |
| ACTIVITY                                          | Platform                  | UC-002, UC-003                                  | Status Anonymised; the row stays with its aggregated results                             |
| EXTENSION, RETENTION_WARNING                      | ACTIVITY                  | UC-038, UC-039                                  | Kept with the Activity                                                                   |
| SCHEDULER_RUN                                     | Platform                  | Scheduler                                       | Kept as operational history                                                              |
| CATEGORY, PRODUCT                                 | ACTIVITY                  | UC-021                                          | Removed only while no Sale or Approval Request refers to them; kept after Anonymisation (Open point 7)       |
| FAMILY                                            | ACTIVITY                  | UC-023 A2                                       | Removed when it dissolves (UC-024 BR-006), or at Anonymisation                           |
| PARTICIPANT                                       | ACTIVITY                  | UC-022, UC-023                                  | UC-023 A3, UC-041, or Anonymisation (UC-037)                                             |
| WALLET (Individual)                               | PARTICIPANT               | With the Participant                            | Removed with the Participant                                                             |
| WALLET (Family)                                   | ACTIVITY                  | UC-024                                          | UC-024 A5 when unused; ends when its Family dissolves (UC-024 BR-006); removed at Anonymisation |
| FAMILY_WALLET_MEMBERSHIP                          | PARTICIPANT and WALLET    | UC-024                                          | UC-024 A4 and A5; with the Participant; when its Family dissolves (UC-024 BR-006)        |
| BAR_SESSION                                       | ACTIVITY                  | First Sale or Approval Request                  | Closed by UC-029; removed at Anonymisation                                               |
| Financial records¹                                | ACTIVITY                  | UC-023, UC-025, UC-026, UC-028, UC-030, UC-031, UC-034, UC-041 | Never changed; Participant and Wallet links emptied on removal or erasure; removed at Anonymisation |
| ACTIVITY_TOTAL, PRODUCT_STATISTIC, AGE_BAND_TREND | ACTIVITY                  | UC-037 step 2                                   | Kept after Anonymisation                                                                 |
| ERASURE_EXCLUSION                                 | Platform                  | UC-041                                          | After the longest backup retention                                                       |

¹ TOP_UP, SALE, SALE_LINE, SALE_PAYMENT, APPROVAL_REQUEST, RESERVATION, REFUND, CORRECTION, CORRECTION_LINE,
CORRECTION_PAYMENT, FAMILY_WALLET_TRANSFER.

## State Models

### Activity States

| From                              | To          | When                                                                                                         | By                                         |
|-----------------------------------|-------------|--------------------------------------------------------------------------------------------------------------|--------------------------------------------|
| –                                 | Preparation | Activity created                                                                                             | Platform Host (UC-002, UC-003)             |
| Preparation                       | Active      | Daily run: planned start date today or earlier, planned end date today or later, Primary Supervisor role exists; anonymisation_date is set | Scheduler (UC-006)                      |
| Preparation                       | Cancelled   | Will not take place                                                                                          | Platform Host, Primary Supervisor (UC-007) |
| Preparation                       | Cancelled   | Planned end date has passed without becoming Active; stopped_automatically true                              | Scheduler (UC-006 A2)                      |
| Active                            | Completed   | Daily run: planned end date lies before today; Waiting Approval Requests are rejected                        | Scheduler (UC-006)                         |
| Active                            | Interrupted | Stops before its planned end; Waiting Approval Requests are rejected                                         | Platform Host, Primary Supervisor (UC-007) |
| Completed, Cancelled, Interrupted | Anonymised  | anonymisation_date reached and the run completed                                                             | Scheduler (UC-037)                         |

No other transition exists: Cancelled is reachable only from Preparation, Interrupted only from Active, and
Anonymised is final. Sales, Top-ups and Approval Requests need Active; Refunds and Corrections need Active,
Completed, Cancelled or Interrupted. Active, Completed and Interrupted always have a Primary Supervisor role.

### Activity Registration Request States

Public: Unconfirmed → Pending (address confirmed within 7 days) → Approved or Rejected; Unconfirmed → removed (link
expired, UC-044). Application: Pending → Approved or Rejected when contact_email is the Requester's own address;
otherwise as Public (UC-001 BR-006). Approved and Rejected are final.

### Bar Session States

Open (closed_at empty; created by the first Sale or Approval Request of the Activity while none is open) → Closed
(UC-029, when started_at plus duration_minutes has passed). Closing rejects every Waiting Approval Request of the
session. Closed is final; the next Sale or Approval Request opens a new Bar Session.

### Approval Request States

- Waiting → Approved: a Supervisor with a reason, while the Bar Session is open, the Product and its Category are
  active and the Participant's Individual Wallet is not negative.
- Waiting → Rejected: a Supervisor with a reason; automatically when the Bar Session closes, the Activity becomes
  Completed or Interrupted (decided_by_id empty); a refused approval when the Product was taken off sale (UC-031
  A4) or the Individual Wallet became negative (UC-031 A5), recorded with the Supervisor who tried to approve.
- Waiting → Cancelled: the creating Member or any Supervisor (UC-033 BR-001).

Only one transition out of Waiting succeeds; the first stored decision wins (UC-031 BR-003). Creation is refused
unless the Activity is Active.

### Invitation States

Valid → Used (account completed) · Valid → Invalidated (a newer Invitation was sent) · Valid → Expired (14 days
passed; derived from expires_at, nothing is written). Used, Invalidated and Expired are final.

### Pending Assignment States

Pending (the row exists) → Claimed (the User Account with the same email address, not Disabled, signs in or completes
its Invitation; the row is replaced by an ACTIVITY_ROLE in one operation, and a claimed Primary Supervisor role
replaces the current Primary Supervisor, applying former_primary_keeps_member) · Pending → Pending (role promoted
to Primary Supervisor for an invited or disabled User Account, UC-004 A7) · Pending → Claimed at once (Primary
Supervisor appointment of an active User Account, UC-004 A8) · Pending → Withdrawn (removed; logged as
Assignment Withdrawn). A Pending Assignment for a disabled User Account stays Pending until the account is restored
and signs in, or, when it was never completed, completes its Invitation.

### User Account States

| From                      | To       | When                                                                                 |
|---------------------------|----------|--------------------------------------------------------------------------------------|
| –                         | Invited  | Created by the Platform Host, by the Platform Bootstrap (UC-000), or for a new email address by UC-004 or UC-008 |
| Invited                   | Active   | Invitation completed (completed_at set)                                              |
| Invited, Active           | Disabled | Platform Host with a reason; platform_host false, roles removed, sign-in methods disabled, Platform-Level Notifications hidden |
| Disabled                  | Active   | Restored and completed_at set; sign-in methods enabled, platform_host and roles not restored |
| Disabled                  | Invited  | Restored and never completed; the held Invitation is sent                            |
| Active                    | Deleted  | Self-deletion (UC-042) or erasure (UC-041), unless protected (see Roles And Access)  |
| Invited, Disabled         | Deleted  | Erasure only (UC-041): these accounts cannot sign in, so cannot delete themselves      |

Deleted is final.

## Roles And Access

- The Platform Host role is platform-wide: USER_ACCOUNT.platform_host. The first Platform Host receives it by completing the Invitation of the Platform Bootstrap (UC-000 BR-003). The Activity roles are rows of ACTIVITY_ROLE.
- Primary Supervisor: at most one per Activity (partial unique key on ACTIVITY_ROLE), exactly one while the Activity
  is Active, Completed or Interrupted until Anonymisation; an Activity in Preparation, or Cancelled from Preparation,
  may have none. The Activity becomes Active only with one (UC-006 BR-004).
- A Primary Supervisor of a protected Activity (Active, Completed, Interrupted) cannot lose the role, lose access, be
  disabled, delete the account or be erased until a replacement holds the role. The new role and the change of the
  former one happen in one operation, applying former_primary_keeps_member (UC-004 BR-003, UC-013 BR-003, UC-042 A1).
- The last active Platform Host cannot be disabled, lose the role, delete the account or be erased (UC-013 BR-002,
  UC-042 A2, UC-041 A4).
- Assistant Supervisor: the same operational and financial permissions as the Primary Supervisor, except appointing
  an Assistant Supervisor, cancelling or interrupting the Activity, receiving retention warnings and receiving the
  general Activity emails (FR-101) (UC-019 BR-001,
  UC-007 BR-001, UC-039 BR-001). Permissions are code, not data; the model stores only the role.
- One User Account per email address: USER_ACCOUNT.email is unique on its lower-case value, and every use case that
  meets an unknown address creates at most one invited User Account for it. A Pending Assignment is matched by email
  address and never creates a second account.
- A Pending Assignment has no foreign key to a User Account, and nothing a Supervisor sees depends on the account's
  status; for a disabled account only Platform Hosts receive a notification (UC-008 BR-004).

## Wallet Balance And Money

**Source of truth.** The financial entries are the source of truth for money: TOP_UP, SALE_PAYMENT, REFUND and
CORRECTION_PAYMENT and FAMILY_WALLET_TRANSFER. WALLET.balance is a cached projection of them:

`balance = Σ TOP_UP.amount − Σ SALE_PAYMENT.amount − Σ REFUND.amount + Σ CORRECTION_PAYMENT.amount + Σ FAMILY_WALLET_TRANSFER.amount (as individual_wallet_id) − Σ FAMILY_WALLET_TRANSFER.amount (as family_wallet_id)`

It is updated in the same transaction as the entry that changes it, while the Wallet row is locked, so that
concurrent Sales and Approval Requests on one Wallet are serialised (NFR-018). A consistency check can recalculate it
from the entries at any time; on a difference, the entries win and the difference is reported.

**Available Balance** is never stored: `balance − Σ open RESERVATION.amount` (released_at empty).

### Financial Invariants

1. Money is a Decimal with precision 10,2 everywhere, stored and calculated as an exact decimal; floating-point
   arithmetic is never used for money (NFR-022).
2. No Sale and no Reservation makes the Available Balance of a Wallet drop below 0.00; the check and the write are
   one operation under the Wallet lock (NFR-018, UC-030 BR-006).
3. A split Sale has one SALE_PAYMENT from the Individual Wallet (its whole Available Balance) and one from the Family
   Wallet for the remainder, after explicit confirmation (UC-028 BR-006). A negative Family Wallet contributes nothing.
4. A Sale Cancellation has one CORRECTION_PAYMENT per SALE_PAYMENT, each returning exactly what that Wallet still
   paid for the Sale after earlier reductions (UC-026 BR-005).
5. A Sale Reduction returns its amount (Σ quantity_reduced × unit_price) to the Family Wallet first, up to what the
   Family Wallet still paid for the Sale, and only the rest to the Individual Wallet; no Wallet gets back more than it
   paid (UC-026 BR-005).
6. Open Reservations reduce the Available Balance; they are released or turned into a Sale in the same operation as
   the decision, cancellation or automatic rejection.
7. Only a Correction can make a balance negative, or a FAMILY_WALLET_TRANSFER that takes the negative balance of an ended Family Wallet to an Individual Wallet (UC-024 BR-006), and only a Top-up Reversal or a lower Top-up Amount takes money
   (UC-026 BR-003). While an Individual Wallet is negative, its Participant gets no Sale and no Approval Request, also
   not paid from the Family Wallet (UC-028 BR-005). A negative Wallet is listed apart, never as a refund task
   (UC-035 BR-002).
8. A Refund is never updated; its only correction is one Refund Reversal of the full amount (refund_id unique), which
   returns the amount to the Wallet.
9. Every Correction refers to the original Top-up, Sale or Refund and carries an explanation; the original stays
   visible.
10. Amounts, dates and Products of financial entries are never updated or deleted before Anonymisation; the only
    permitted change is emptying participant_id and the wallet_id of the Individual Wallet, and replacing notes,
    explanations and reasons linked to the Participant, and Family Wallet notes and Correction explanations confirmed as referring to the
    Participant (UC-023 BR-008), by a neutral text, without changing any balance, when a Participant is removed or erased (NFR-017).
    recorded_by_id, created_by_id and decided_by_id keep pointing to the User Account, which becomes an anonymous
    record when deleted.
11. Purchase Limits count the units of completed Sales of the Bar Session after every Correction, without Exception
    lines; a cancelled Sale counts no units (UC-028 BR-003).

## Privacy And Deletion

Personal data per field, and what each event does to it. "—" means the event does not touch the field.

| Field                                                                                                       | Anonymisation (UC-037)        | Participant removal (UC-023 A3)               | User Account deletion (UC-042)                      | Disabling (UC-013)                       | Erasure (UC-041)              |
|-------------------------------------------------------------------------------------------------------------|-------------------------------|-----------------------------------------------|-----------------------------------------------------|------------------------------------------|-------------------------------|
| PARTICIPANT first_name, surname, date_of_birth, family_id                                                   | Row removed                   | Row removed                                   | —                                                   | —                                        | As Participant removal        |
| Individual WALLET, FAMILY_WALLET_MEMBERSHIP                                                                 | Removed                       | Removed                                       | —                                                   | —                                        | As Participant removal        |
| Family WALLET name, FAMILY                                                                                  | Removed                       | Name replaced by a neutral name; kept while other members remain; with a single member left, FAMILY removed and the Family WALLET removed or ended (UC-024 BR-006) | —                                                   | —                                        | As Participant removal        |
| participant_id of SALE, APPROVAL_REQUEST; wallet_id of TOP_UP, SALE_PAYMENT, REFUND, RESERVATION, CORRECTION_PAYMENT; FAMILY_WALLET_TRANSFER.individual_wallet_id | Rows removed          | Emptied where they refer to the Participant or its Individual Wallet; Family Wallet links stay; amounts, dates and Products unchanged | —                                                  | —                                        | As Participant removal        |
| SALE.participant_age                                                                                        | Removed after aggregation     | Kept, without link (Open point 1)             | —                                                   | —                                        | As Participant removal        |
| Free text: TOP_UP.note, REFUND.note, CORRECTION.explanation, APPROVAL_REQUEST explanation and decision_reason | Removed                     | Replaced by a neutral text; Family Wallet notes only when confirmed after a whole-word first-name or surname match that ignores case and accents; other notes unchanged (UC-023 BR-003, BR-008) | —                                                   | —                                        | As Participant removal        |
| USER_ACCOUNT email, name, disabled_reason, last_selected_activity_id                                        | —                             | —                                             | Emptied; the row stays as anonymous record, status Deleted | Kept                              | As account deletion           |
| SIGN_IN_METHOD, KNOWN_DEVICE, INVITATION, PASSWORD_RESET, EMAIL_CHANGE_REQUEST, NOTIFICATION of the account | —                             | —                                             | Removed                                             | Sign-in methods disabled; others kept    | As account deletion           |
| ACTIVITY_ROLE, PENDING_ASSIGNMENT of the account                                                            | Roles kept; unclaimed Pending Assignments removed (OQ-089) | —                                             | Removed                                             | Roles removed; earlier Pending Assignments withdrawn, later ones kept | As account deletion           |
| recorded_by_id, decided_by_id, created_by_id, granted_by_id, stopped_by_id, extended_by_id, linked_by_id    | Removed with the entries      | —                                             | Point to the anonymous record                       | —                                        | As account deletion           |
| NOTIFICATION linked to an Approval Request                                                                  | Removed with the request      | Kept; shows no Participant                    | Removed when the account is the recipient           | —                                        | As Participant removal        |
| SECURITY_AUDIT_LOG_ENTRY subject_email                                                                      | —                             | —                                             | Emptied for the account's address                   | —                                        | Emptied                       |
| ACTIVITY_REGISTRATION_REQUEST contact_email, proposed_supervisor_name                                       | —                             | —                                             | requester_id points to the anonymous record         | —                                        | Not covered (Open point 2)    |

- **Sequence and allowed aggregates.** Anonymisation stores ACTIVITY_TOTAL, PRODUCT_STATISTIC and AGE_BAND_TREND first,
  then removes Participants, Wallets, Families, Bar Sessions and every financial entry of the Activity in one
  transaction or in resumable steps (NFR-019). Only the aggregates, the catalogue, the Activity row, its roles,
  Extensions and Retention Warnings remain, and notifications about Approval Requests are removed with them; none of them links to a Participant (UC-037 BR-004).
- **Blocking conditions.** A Participant is removed or erased only while the Individual Wallet balance is 0.00, no
  Reservation is open, no Approval Request is Waiting, and the Participant is not the last member of a Family Wallet
  with a balance, an open Reservation or a financial entry while at least two other Participants stay in its Family; a removal
  that leaves a Family with a single Participant is refused only while its Family Wallet has an open Reservation (UC-023 BR-003, BR-006, UC-024 BR-006). A User Account is deleted or
  erased only when it is not the Primary Supervisor of a protected Activity and not the last active Platform Host.
- **Security Audit Log.** Entries keep their content and point to the anonymous User Account after deletion; they
  are removed when the documented retention period ends (NFR-021).
- **Backups and archives.** Backups and archives are not changed record by record: they expire after a documented,
  short retention, non-modifiable backups are isolated, and a restore applies every ERASURE_EXCLUSION and every
  Anonymisation already done before the data is used again (NFR-020, NFR-024, UC-041 BR-002). Generated exports with
  Participant data are deleted at most 1 hour after generation and are never stored as entities (NFR-023).

## Dates And Time

- **Date** attributes are calendar dates without a time: planned_start_date, planned_end_date, anonymisation_date,
  new_anonymisation_date, date_of_birth. Activity dates are evaluated in ACTIVITY.time_zone, in which a day starts at
  00:00 (UC-006 BR-001).
- **DateTime** attributes are absolute instants, stored with time zone and shown in the Activity's time zone: every
  attribute ending in `_at`, deadline, blocked_until and scheduled_for.
- ACTIVITY.time_zone is an IANA time zone name, Europe/Brussels by default, configurable per Activity while in
  Preparation (C-022, UC-005 BR-005).
- The date of an instant, such as a cancellation date or the date of a Sale for participant_age, is taken in the
  Activity's time zone.
- The Bar Session duration is a whole number of minutes, 90 by default, configurable per Activity and copied into
  each Bar Session when it starts.
- No Member shift, attendance, presence or availability schedule is stored (C-015, UC-020 BR-001). The overlap
  warning of UC-008 is calculated from Activity dates and roles and not stored.

## Indexes And Lookups

Recommendations for the migration layer; the unique keys among them are also constraints above.

| Purpose                    | Index                                                                                                                                       |
|----------------------------|---------------------------------------------------------------------------------------------------------------------------------------------|
| Participant search         | PARTICIPANT (activity_id, lower(surname)) and (activity_id, lower(first_name)), for prefix search (FR-059, NFR-001)                        |
| Exact duplicate            | Unique PARTICIPANT (activity_id, lower(first_name), lower(surname), date_of_birth) where date_of_birth is set                              |
| Possible duplicate         | PARTICIPANT (activity_id, lower(first_name), lower(surname))                                                                                |
| Email matching             | Unique USER_ACCOUNT (lower(email)); SECURITY_AUDIT_LOG_ENTRY (lower(subject_email))                                                         |
| Pending Assignment claim   | Unique PENDING_ASSIGNMENT (activity_id, lower(email)); PENDING_ASSIGNMENT (lower(email))                                                   |
| Activity-role lookup       | Unique ACTIVITY_ROLE (activity_id, user_account_id); ACTIVITY_ROLE (user_account_id); unique ACTIVITY_ROLE (activity_id) where role is Primary Supervisor |
| Active catalogue           | CATEGORY (activity_id, active); PRODUCT (category_id, active)                                                                               |
| Wallet entries and history | TOP_UP (wallet_id, recorded_at); REFUND (wallet_id, recorded_at); SALE_PAYMENT (wallet_id); CORRECTION_PAYMENT (wallet_id); CORRECTION (top_up_id), (sale_id) |
| Purchase Limit counting    | SALE (bar_session_id, participant_id); SALE_LINE (sale_id, product_id)                                                                      |
| Open Reservations          | RESERVATION (wallet_id) where released_at is empty                                                                                          |
| Waiting Approval Requests  | Unique APPROVAL_REQUEST (participant_id, product_id) where status is Waiting; APPROVAL_REQUEST (bar_session_id, status)                    |
| Open Bar Session           | Unique BAR_SESSION (activity_id) where closed_at is empty                                                                                   |
| Notification Centre        | NOTIFICATION (recipient_id, handled_at, created_at); NOTIFICATION (approval_request_id)                                                    |
| Scheduler idempotency      | Unique SCHEDULER_RUN (run_type, scheduled_for); unique RETENTION_WARNING (activity_id, warning_type, anonymisation_date)                   |
| Status and retention dates | ACTIVITY (status, planned_start_date), (status, planned_end_date), (status, anonymisation_date)                                            |
| Expired requests           | ACTIVITY_REGISTRATION_REQUEST (status, confirmation_sent_at)                                                                                |
| Audit retention            | SECURITY_AUDIT_LOG_ENTRY (occurred_at)                                                                                                      |

## Source And Derived Data

| Data                                              | Kind                 | Source of truth                                                                          |
|---------------------------------------------------|----------------------|------------------------------------------------------------------------------------------|
| WALLET.balance                                    | Cached projection    | TOP_UP, SALE_PAYMENT, REFUND, CORRECTION_PAYMENT                                         |
| Available Balance                                 | Calculated           | WALLET.balance and open RESERVATION rows                                                 |
| Corrected Sale quantity                           | Calculated           | SALE_LINE.quantity minus CORRECTION_LINE.quantity_reduced                                |
| SALE.total, SALE_LINE.line_total                  | Stored, checked      | SALE_LINE quantity and unit_price at the time of the Sale                                |
| SALE.participant_age                              | Stored snapshot      | PARTICIPANT.date_of_birth and the Sale date; kept for aggregation                        |
| ACTIVITY.anonymisation_date, extensions_used      | Cached               | planned_end_date or stopped_at, and the EXTENSION rows                                   |
| ACTIVITY_TOTAL, PRODUCT_STATISTIC, AGE_BAND_TREND | Derived, then source | Calculated once from the financial entries; after Anonymisation the only remaining record |
| Bar Session due time                              | Calculated           | started_at plus duration_minutes                                                         |
| Invitation expiry                                 | Calculated           | expires_at                                                                               |
| SCHEDULER_RUN status and counts                   | Operational state    | The run itself; no business decision reads it                                            |
| NOTIFICATION read_at, handled_at, email_sent_at   | Operational state    | The recipient's actions and the hand-over to the Email Service                           |
| Closing Overview, overlap warning                 | Calculated           | Wallets and Reservations; Activity dates and roles                                       |

## Idempotency And Operational Safety

- **Scheduler runs.** One SCHEDULER_RUN per run_type and scheduled_for; a run whose key is already Running or
  Succeeded is not started again. Every run selects its work from the current state and records failures per record
  without stopping, so running it twice changes nothing more.
- **Activity status.** Each transition is a conditional update on the expected current status (for example
  Preparation → Active only where status is still Preparation), so a repeated daily run does nothing.
- **Invitations.** Expiry writes nothing; sending a new Invitation invalidates the earlier ones in the same
  transaction, and using one sets used_at only where used_at and invalidated_at are still empty.
- **Anonymisation.** The aggregates are written once (ACTIVITY_TOTAL is unique per Activity, and its existence means
  the aggregates are stored); the removal runs in one transaction or in resumable steps that only delete; the status
  becomes Anonymised last. A repeated run after a failure gives the same result (NFR-019, UC-037 BR-006).
- **Retention warnings.** An in-app warning is added only when its RETENTION_WARNING row can be inserted, and a missing email is sent again only while email_sent_at is empty; an Extension changes
  anonymisation_date and therefore the key of the next warning.
- **Expired registration requests.** UC-044 deletes only Unconfirmed requests whose link expired; a second run finds
  nothing.
- **Bar Session close.** A conditional update where closed_at is empty; rejecting its Waiting Approval Requests is part
  of the same transaction.
- **Duplicate import detection.** The exact-duplicate unique key refuses a second import of the same row, also under
  concurrent imports; possible duplicates are a review step, not a key.
- **Approval Request decisions.** A decision, cancellation or automatic rejection is a conditional update where status
  is still Waiting; only the first succeeds (UC-031 BR-003), and the others see the stored outcome (UC-031 A3).
- **Financial writes.** An entry, its payments and the balance projection are written in one transaction. A repeated
  submission of the same Sale, Top-up, Refund or Correction from the screen must not create a second entry; the
  implementation carries an operation key for that (recommendation, no business rule).

## Open Points

Each point is tracked in docs/open_questions.md; none blocks the model. Points marked resolved are settled in the
specification and the model, and stay listed for their history.

1. **Age-band counting after removal** (OQ-083, resolved 2026-12-30).
2. **Registration request retention** (OQ-084).
3. **Security Audit Log retention period** (OQ-085).
4. **Several corrections of one entry** (OQ-086, resolved 2026-12-30).
5. **Several Family Wallets per Family** (OQ-087, resolved 2026-12-30).
6. **A Family with one member** (OQ-088, resolved 2026-12-30).
7. **Catalogue, roles and Pending Assignments after Anonymisation** (OQ-089, resolved 2026-12-30).
8. **Granting the Platform Host role** (OQ-090, resolved 2026-12-30).
9. **A second Primary Supervisor appointment for another email address while one is pending** (OQ-091).
