# ADR-005: Keep sequence ids on the server and send random public ids over the wire

**Status:** Accepted
**Date:** 2026-12-30
**Requirements:** C-005, C-006, C-018, C-019, NFR-015, NFR-016

## Context

Every table has a `Long` primary key from a sequence (C-005, C-006, the Flyway layer skill). Such an id counts up:
seen in an address or on a device, it tells how many User Accounts, Activities or Participants exist, and it invites
guessing the next one. NFR-015 (Activity isolation) and NFR-016 (no account enumeration) ask that nothing outside an
actor's rights can be found that way, and C-018 and C-019 that personal data is not linked once a User Account is
deleted or a Participant anonymised. Vaadin Flow keeps the component state on the server, so lists and buttons never
show a database id; only page addresses, links and values a device keeps (the Passkey user handle) leave the server.
Maarten Casteels (product owner and developer) decided on 2026-12-30 that User Accounts (Members, Supervisors,
Platform Hosts), Activities and Participants never show their id.

## Decision

- Primary keys stay `Long` from a sequence and never leave the server: not in a page address, a link, an email, a
  file, or a value a device keeps.
- An entity that is named outside the server gets a `public_id`: a random UUID v4 (`java.util.UUID.randomUUID()`,
  created by the application), unique, written as its 36 characters. USER_ACCOUNT, ACTIVITY and PARTICIPANT have one
  now; another entity gets one when a use case first names it outside the server.
- The public id of a deleted User Account and of an anonymised Participant is replaced by a new random value, so an
  old address leads nowhere.
- A Passkey device knows its User Account only by the random `passkey_user_handle`, never by the id or the public id.
- Links in emails keep using single-use random tokens that are stored only as a hash.

## Consequences

- Addresses cannot be counted or guessed, and an address that leaks names no row of another Activity.
- Every lookup from an address goes through the unique `public_id` index; the joins inside the database keep the
  small sequence keys.
- Alternatives considered: UUID primary keys everywhere, which make every key and index larger and break the sequence
  convention of the migrations; and ULIDs, which need a library and carry their creation time, telling when a User
  Account or Participant was created.
