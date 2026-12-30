# Use Case: Sign Out

## Overview

**Use Case ID:** UC-045  
**Use Case Name:** Sign Out  
**Primary Actor:** Staff User  
**Goal:** End one's own session, so that nobody else continues in it on a shared device.  
**Trigger:** Staff User chooses "Afmelden", or does nothing in the operational application for 30 minutes.  
**Status:** Approved  

**Requirements:** [FR-121, NFR-008, NFR-025, C-012](../requirements.md)

## Preconditions

- Staff User signed in to the operational application (UC-011).

## Main Success Scenario

1. Staff User chooses "Afmelden", which every screen of the operational application offers after sign-in.
2. System ends the session of the Staff User in this browser, so that no screen of the operational application opens in it any more, and keeps the Activity the Staff User selected last (UC-011 BR-004); sessions of the same User Account in other browsers stay.
3. System shows the sign-in with the message "Je bent afgemeld." (C-012).

## Alternative Flows

### A1: Signed Out After Inactivity

**Trigger:** The Staff User has done nothing in the operational application for 30 minutes instead of choosing "Afmelden" (step 1) (BR-001)  
**Flow:**

1. When the 30 minutes have passed, System ends the session as in step 2.
2. When the Staff User next opens or uses any screen of the operational application, System shows the sign-in with the message "Je bent automatisch afgemeld omdat je 30 minuten niet actief was." instead (C-012).
3. Use case ends.

## Postconditions

### Success Postconditions

- The session in this browser is ended; opening a screen of the operational application, also by going back in the browser, needs a new sign-in (UC-011).
- The Activity the Staff User selected last is kept for the next sign-in.

### Failure Postconditions

- No session stays usable longer than 30 minutes after the last action of the Staff User (BR-001).

## Business Rules

### BR-001: Sign-out After Inactivity

A session ends 30 minutes after the last action of the Staff User that reaches the platform: opening a screen, a value entered in a field and left, a chosen action, or typing in a search field that shows its results while the Staff User types. Scrolling, moving the pointer and typing in any other field that has not been left do not count; an action 30 minutes after the last one or later finds the session ended. What an open screen sends by itself, without an action of the Staff User, does not count, so an open screen left alone on a shared device is signed out too (NFR-025).
