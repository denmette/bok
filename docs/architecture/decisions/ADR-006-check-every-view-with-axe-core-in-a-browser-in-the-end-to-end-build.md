# ADR-006: Check every view with axe-core in a browser in the end-to-end build

**Status:** Accepted
**Date:** 2026-12-30
**Requirements:** NFR-008

## Context

NFR-008 asks that the public website and the operational application meet WCAG 2.1 level AA, and that automated
axe-core checks report no violation of impact serious or critical on any view. The product owner added that it holds
for every page and every component (OQ-237). The use case scenarios run with Vaadin Browserless (ADR-001): there is no
browser, no rendered page and no CSS, so axe-core cannot run there. Vaadin's component library brings accessible
components, but the pages we compose from them, our own styles and our own components still need checking.

## Decision

- One end-to-end test opens every view of the application in a headless Chromium through Playwright, as a visitor and
  as a signed-in Platform Host, and runs axe-core on each with Deque's `com.deque.html.axe-core:playwright` library
  (test scope), with the WCAG 2.0, 2.1 A and AA rules.
- The test fails on any violation of impact serious or critical; Vaadin's development tooling (Copilot) is excluded,
  because it is not part of the application.
- It runs with the browser tests, in `./mvnw verify -Pe2e`; the normal `./mvnw verify` does not start a browser.
- A new view is checked without change to the test: the test takes the views from the registered routes.

## Consequences

- An accessibility regression on any view fails the end-to-end build, not only the views a test case passes.
- The normal build stays as fast as it is; an accessibility regression is found when the end-to-end build runs, so
  that build runs before a release and in CI.
- axe-core finds about half of the WCAG problems; keyboard use, screen reader order and meaningful texts still need a
  look by hand.
- Alternatives considered: the axe-core script file kept in the test resources and injected by hand (no new
  dependency, but updated by hand); the check in every build (finds a regression at once, but every build needs a
  browser).
