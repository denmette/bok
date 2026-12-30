package dev.casteels.baropkamp.account;

/**
 * UC-010 A3 and A5 at step 5: the check again of the Invitation failed, and nothing was stored (BR-004).
 */
public class InvitationRefusedException extends RuntimeException {

    private final transient OpenedInvitation refusal;

    InvitationRefusedException(OpenedInvitation refusal) {
        super("The Invitation was refused: " + refusal);
        this.refusal = refusal;
    }

    /** {@link OpenedInvitation.NoLongerValid} or {@link OpenedInvitation.Disabled}. */
    public OpenedInvitation refusal() {
        return refusal;
    }
}
