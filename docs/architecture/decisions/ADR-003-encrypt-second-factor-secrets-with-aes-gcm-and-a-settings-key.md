# ADR-003: Encrypt Second Factor secrets with AES-256-GCM and a key from the server settings

**Status:** Accepted  
**Date:** 2026-12-28  
**Requirements:** C-024, NFR-013, FR-120

## Context

A Second Factor (UC-046) is a secret from which an authenticator app or password manager derives a new
verification code every 30 seconds. To check a code, the platform must read the secret back, so it cannot be hashed
like a password (ADR-002). Stored as plain text in SIGN_IN_METHOD.second_factor_credential, every secret would be
readable from a copy of the database or a backup, and whoever holds the copy could produce the codes of every
User Account. C-024 requires that a copy of the database without the key reveals no secret. Decided by
Maarten Casteels (product owner and developer) on 2026-12-28.

## Decision

- The secret is encrypted with AES-256-GCM through the JDK's own `javax.crypto` API, with a new random 96-bit nonce
  for every encryption; the stored value holds a version prefix, the nonce and the ciphertext with its tag, in
  Base64.
- The 256-bit key is read from the server settings (an environment variable mapped to a Spring property) at start-up;
  it never appears in code, the database, backups or logs. The application does not start without a valid key.
- Local runs and tests use a fixed key that exists only for them, in the test configuration; it is no secret of
  any real installation.

## Consequences

- A database copy or backup on its own reveals no secret; the key has to be lost as well.
- The key must be kept and backed up separately from the database: without it, no stored Second Factor can be checked,
  and every Staff User with one would have to set it up again.
- Rotating the key needs a re-encryption run; the version prefix leaves room for it.
- Alternatives considered: relying on database and backup protection only (simpler, but every copy reveals every
  secret), and a key management service (stronger, but no such service is part of the MVP's hosting).
