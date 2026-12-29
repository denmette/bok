package dev.casteels.baropkamp.booking;

/**
 * What the Requester is told after submitting an Activity Registration Request.
 */
public enum SubmitOutcome {
    /** A1: submitted in the application with the address of the User Account; pending at once (BR-006). */
    SUBMITTED,
    /** Step 5 and A5: the thanks message, whether or not an email went out (UC-001 BR-005). */
    CONFIRMATION_SENT,
    /** A4: the Email Service did not accept the confirmation email; nothing was stored. */
    CONFIRMATION_NOT_SENT
}
