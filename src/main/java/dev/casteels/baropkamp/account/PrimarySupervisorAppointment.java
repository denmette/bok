package dev.casteels.baropkamp.account;

/**
 * The result of UC-004: what happened to the appointed person and whether the email was sent (UC-004 A9).
 */
public record PrimarySupervisorAppointment(Outcome outcome, String name, String activityName, boolean emailSent) {

    /** How the appointment ended. */
    public enum Outcome {
        /** Step 5, A6, A8: the User Account is Primary Supervisor now. */
        APPOINTED,
        /** A1, A2, A7: an invited User Account has a Pending Assignment and an Invitation. */
        INVITED,
        /** A3, A7: a disabled User Account has a Pending Assignment; no email. */
        DISABLED,
        /** UC-004 A10: the User Account already is the Primary Supervisor; nothing changed. */
        ALREADY_PRIMARY
    }
}
