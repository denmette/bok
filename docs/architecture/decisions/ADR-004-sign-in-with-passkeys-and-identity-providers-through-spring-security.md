# ADR-004: Sign in with Passkeys and Identity Providers through Spring Security, without a sign-in broker

**Status:** Accepted
**Date:** 2026-12-30
**Requirements:** C-002, C-021, FR-020, FR-021

## Context

FR-020 and FR-021 let a Staff User sign in through an Identity Provider such as Google, or with a Passkey, next to
the password with a Second Factor that is already built (ADR-002, ADR-003). C-002 fixes Spring Boot as the
application framework, and C-021 requires every personal data of the platform to be stored and processed inside the
European Economic Area. A hosted sign-in broker (Auth0, Okta, Clerk and similar) would sit between the Staff User and
the Identity Provider and process every sign-in of the platform's staff as one more data processor. Spring Security
already offers both sign-in methods itself: Passkeys (WebAuthn), which need `com.webauthn4j:webauthn4j-core`, and the
OAuth2/OpenID Connect login that `spring-boot-starter-security-oauth2-client` brings. Maarten Casteels (product owner
and developer) decided on 2026-12-30 to build Passkeys first and to connect Google himself, without a broker.

## Decision

- Passkeys are registered (UC-010) and verified (UC-011) with Spring Security's WebAuthn support;
  `com.webauthn4j:webauthn4j-core` is a runtime dependency. The credentials are stored in the platform's own database.
- Identity Providers are connected directly through Spring Security's OAuth2/OpenID Connect login, starting with
  Google. Their client id and secret are server settings, never part of the code or the repository.
- No hosted sign-in broker is used.
- The scenarios sign in against `no.nav.security:mock-oauth2-server` (test scope) instead of a real Identity Provider.

## Consequences

- No further company processes the sign-ins of the platform, and a Passkey works without any outside service.
- Each further Identity Provider (Microsoft, for example) is configured and tested on its own, and Google's own
  processing of a Google sign-in remains part of the Privacy Information.
- The project carries two more libraries with their own security updates; Renovate or Dependabot keeps them current.
- Alternatives considered: a hosted broker such as Auth0, which bundles several Identity Providers behind one
  connection but adds a data processor whose free tier and data location can change; and a self-hosted Keycloak,
  which adds a server to run and keep secure.
