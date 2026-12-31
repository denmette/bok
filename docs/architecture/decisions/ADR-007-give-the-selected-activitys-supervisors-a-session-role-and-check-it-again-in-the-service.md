# ADR-007: Give the Selected Activity's Supervisors a session role and check it again in the service

**Status:** Accepted
**Date:** 2026-12-31
**Requirements:** NFR-015, NFR-008

## Context

NFR-015 says no request returns or changes data of an Activity in which the Staff User has no role. Until UC-005 the
only screens limited to a role were the Platform Host's, guarded by the Spring Security role `PLATFORM_HOST` that the
sign-in grants (`@RolesAllowed` on the view, `@PreAuthorize` on the service). UC-005 Configure Activity Settings is
the first screen for a Supervisor, and a role in an Activity is not a platform-wide role: a Staff User can be
Supervisor of one Activity and Member of another, and the role of the Selected Activity decides the permissions
(UC-016 BR-001). Roles also change while a Staff User is signed in (UC-004, UC-015, UC-020). The navigation lists only
the screens the Staff User may open, grouped by role (NFR-008: no entry that leads to a refusal).

## Decision

- When a Staff User selects an Activity (sign-in, UC-016, UC-011 A9), the session gets the Spring Security role
  `SUPERVISOR` exactly when the role in that Activity is Primary Supervisor or Assistant Supervisor, and loses it
  otherwise; `StaffUserSession` keeps it in step with the Selected Activity, also when the sign-in is renewed.
- Supervisor screens carry `@RolesAllowed("SUPERVISOR")`, so the navigation shows them in the section "Leiding" only
  to a Supervisor of the Selected Activity, and the router refuses them to anyone else.
- Every service method of a Supervisor use case carries `@PreAuthorize("hasRole('SUPERVISOR')")` and checks the role
  of the signed-in Staff User in that Activity again in the database before it reads or changes data; without that role
  it throws `AccessDeniedException`.

## Consequences

- Supervisor screens use the same mechanism as the Platform Host screens; a view declares its role and the shared
  layout stays free of features.
- The session role is a convenience for the navigation; the database check is the guard, so a role removed while the
  Staff User is signed in stops access at the next request even though the session still holds `SUPERVISOR`.
- A screen for Members, or for one of the two Supervisor roles only, needs a further session role or a narrower
  service check.
- Alternatives considered: a check in each view only, with the menu entry shown to every Staff User (entries that lead
  to a refusal, and the rule repeated per view); loading the role from the database on every navigation instead of at
  selection (a query per page view for the same answer the service checks anyway).
