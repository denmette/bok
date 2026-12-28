# ADR-002: Hash passwords with Argon2id through Spring Security and Bouncy Castle

**Status:** Accepted
**Date:** 2026-12-28
**Requirements:** NFR-012, NFR-013

## Context

NFR-012 says passwords are stored only as an Argon2id hash, with at least the parameters the OWASP Password Storage
Cheat Sheet recommends, and that no plaintext or reversible form exists. Password sign-in with a second factor
(UC-011 A2, NFR-013) is the first sign-in method that will be built. The project already uses Spring Security.
Spring Security's `Argon2PasswordEncoder` computes Argon2id with Bouncy Castle (`org.bouncycastle:bcprov-jdk18on`).
Spring Boot does not manage that library, so it comes with a version of its own. Maarten Casteels (product owner and
developer) decided on 2026-12-28 to add it.

## Decision

- Passwords are hashed and verified with Spring Security's `Argon2PasswordEncoder`, using the OWASP minimum for
  Argon2id: 19 MiB of memory, 2 iterations and a parallelism of 1, with a 16-byte salt and a 32-byte hash.
- `org.bouncycastle:bcprov-jdk18on` is a runtime dependency. Its version is a property in `pom.xml`, and Renovate
  or Dependabot keeps it current.
- The second factor (TOTP) is computed with the Java platform's own cryptography (`javax.crypto.Mac`, HMAC-SHA1 as
  RFC 6238 defines it), so it adds no library.

## Consequences

- The hashing follows a maintained implementation instead of our own code, and it is checked against NFR-012 in one
  place.
- The project carries one more dependency with its own security updates, outside the Spring Boot BOM.
- Every password verification costs about 19 MiB of memory for a short time. This is acceptable for the number of
  Staff Users of the platform, and the block of UC-011 BR-002 limits how many attempts come in.
- Alternatives considered: `de.mkammerer:argon2-jvm`, which binds the native reference implementation and needs a
  native library on every platform; and a hash from the JDK alone, which has no Argon2id and so does not meet NFR-012.
