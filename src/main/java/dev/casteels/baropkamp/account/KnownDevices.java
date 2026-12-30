package dev.casteels.baropkamp.account;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * UC-011 BR-006 and A5: recognises the device of a sign-in, and notifies the Staff User of a new one.
 */
@Component
public class KnownDevices {

    private static final Logger LOG = LoggerFactory.getLogger(KnownDevices.class);
    private static final Duration DEVICE_VALIDITY = Duration.ofDays(365);
    private static final String DEVICE_IDENTIFIER = "[A-Za-z0-9_-]{43}";

    private final KnownDeviceRepository knownDeviceRepository;
    private final SignInMailer signInMailer;
    private final TransactionTemplate transactionTemplate;
    private final SecureRandom random = new SecureRandom();

    public KnownDevices(KnownDeviceRepository knownDeviceRepository, SignInMailer signInMailer,
            TransactionTemplate transactionTemplate) {
        this.knownDeviceRepository = knownDeviceRepository;
        this.signInMailer = signInMailer;
        this.transactionTemplate = transactionTemplate;
    }

    /** The identifier the browser holds, or a new one when it holds none or a malformed one. */
    public String identifier(String browserIdentifier) {
        return browserIdentifier != null && browserIdentifier.matches(DEVICE_IDENTIFIER)
                ? browserIdentifier : newDeviceIdentifier();
    }

    /** Keeps a known device known; notifies the Staff User of a new one (A5). Runs after the sign-in commits. */
    public void recognise(SignedInStaffUser staffUser, String deviceIdentifier, String userAgent,
            OffsetDateTime now) {
        OffsetDateTime signedInAt = now.truncatedTo(ChronoUnit.SECONDS);
        String fingerprint = fingerprint(deviceIdentifier);
        String device = signInMailer.deviceDescription(userAgent);
        boolean known = Boolean.TRUE.equals(transactionTemplate.execute(status -> {
            if (!knownDeviceRepository.isKnown(staffUser.userAccountId(), fingerprint,
                    now.minus(DEVICE_VALIDITY))) {
                return false;
            }
            // UC-011 BR-006: A sign-in from a known device keeps it known for another year.
            knownDeviceRepository.recordSeen(staffUser.userAccountId(), fingerprint, device, signedInAt);
            return true;
        }));
        if (!known) {
            notifyNewDevice(staffUser, fingerprint, device, signedInAt);
        }
    }

    /**
     * UC-011 BR-006: the device a User Account is completed on (UC-010 step 7) becomes known, without a sign-in
     * notification. Runs inside the transaction of the completion.
     */
    public void completedOn(long userAccountId, String deviceIdentifier, String userAgent, OffsetDateTime now) {
        knownDeviceRepository.recordSeen(userAccountId, fingerprint(deviceIdentifier),
                signInMailer.deviceDescription(userAgent), now.truncatedTo(ChronoUnit.SECONDS));
    }

    // UC-011 A5: A new device gets the sign-in notification, and is known once the Email Service accepted it.
    private void notifyNewDevice(SignedInStaffUser staffUser, String fingerprint, String device,
            OffsetDateTime signedInAt) {
        try {
            signInMailer.sendSignInNotification(staffUser.name(), staffUser.email(), signedInAt, device);
        }
        catch (MailException ex) {
            // UC-011 A10: the device stays unknown, so the next sign-in from it sends the notification again
            LOG.warn("Sign-in notification for User Account {} was not sent", staffUser.userAccountId(), ex);
            return;
        }
        transactionTemplate.executeWithoutResult(status ->
                knownDeviceRepository.recordSeen(staffUser.userAccountId(), fingerprint, device, signedInAt));
    }

    private String newDeviceIdentifier() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // UC-011 BR-006: Only a hash of the identifier in the browser is kept.
    private static String fingerprint(String deviceIdentifier) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(deviceIdentifier.getBytes(StandardCharsets.US_ASCII)));
        }
        catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }
}
