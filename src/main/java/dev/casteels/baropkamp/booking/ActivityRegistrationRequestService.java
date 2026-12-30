package dev.casteels.baropkamp.booking;

import dev.casteels.baropkamp.Platform;
import dev.casteels.baropkamp.account.UserAccountRepository;
import dev.casteels.baropkamp.account.UserAccountStatus;
import dev.casteels.baropkamp.activity.ActivityService;
import dev.casteels.baropkamp.notification.NotificationRepository;
import dev.casteels.baropkamp.notification.NotificationType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.validation.annotation.Validated;

/**
 * Activity Registration Requests: asking the Platform Host to run a new Activity.
 */
@Service
@Validated
@Transactional(readOnly = true)
public class ActivityRegistrationRequestService {

    private static final Logger LOG = LoggerFactory.getLogger(ActivityRegistrationRequestService.class);

    static final Duration CONFIRMATION_VALIDITY = Duration.ofDays(7);
    static final int MAX_UNCONFIRMED_PER_ADDRESS = 3;
    private final ActivityRegistrationRequestRepository repository;
    private final ConfirmationMailer confirmationMailer;
    private final DecisionMailer decisionMailer;
    private final ActivityService activityService;
    private final NotificationRepository notificationRepository;
    private final UserAccountRepository userAccountRepository;
    private final Clock clock;

    public ActivityRegistrationRequestService(ActivityRegistrationRequestRepository repository,
            ConfirmationMailer confirmationMailer, DecisionMailer decisionMailer, ActivityService activityService,
            NotificationRepository notificationRepository, UserAccountRepository userAccountRepository, Clock clock) {
        this.repository = repository;
        this.confirmationMailer = confirmationMailer;
        this.decisionMailer = decisionMailer;
        this.activityService = activityService;
        this.notificationRepository = notificationRepository;
        this.userAccountRepository = userAccountRepository;
        this.clock = clock;
    }

    /**
     * The date of today in the time zone of the platform, against which the planned start date is checked.
     */
    public LocalDate today() {
        return LocalDate.now(clock.withZone(Platform.ZONE));
    }

    /**
     * UC-001 steps 3–5: stores a public request as unconfirmed after the Email Service accepted its
     * confirmation email; A2 for invalid details, A4 when the email is not accepted, A5 at the limit.
     * @throws InvalidPlannedDatesException A2, when the dates break UC-001 BR-002
     */
    @Transactional
    public SubmitOutcome submitPublic(@Valid SubmitActivityRegistrationRequest details) {
        return submitWithConfirmation(checked(details), null);
    }

    /**
     * UC-001 A1: stores a request of a signed-in Staff User, its Requester; pending at once when the contact
     * email address is that of the User Account, otherwise as in steps 5–7.
     * @throws InvalidPlannedDatesException A2, when the dates break UC-001 BR-002
     */
    @Transactional
    public SubmitOutcome submitInApplication(long requesterId, String accountEmail,
            @Valid SubmitActivityRegistrationRequest details) {
        SubmitActivityRegistrationRequest request = checked(details);
        // UC-001 BR-006: The address of the User Account is already confirmed: pending at once.
        if (request.contactEmail().equalsIgnoreCase(accountEmail)) {
            repository.insertPendingInApplication(request, requesterId, OffsetDateTime.now(clock));
            return SubmitOutcome.SUBMITTED;
        }
        return submitWithConfirmation(request, requesterId);
    }

    private SubmitActivityRegistrationRequest checked(SubmitActivityRegistrationRequest details) {
        SubmitActivityRegistrationRequest request = details.stripped();
        // UC-001 BR-002: The start date is today or later, the end date on or after the start date.
        if (request.plannedStartDate().isBefore(today())) {
            throw new InvalidPlannedDatesException("The planned start date lies in the past");
        }
        if (request.plannedEndDate().isBefore(request.plannedStartDate())) {
            throw new InvalidPlannedDatesException("The planned end date lies before the planned start date");
        }
        return request;
    }

    /** UC-001 step 5, A4 and A5, for a public request (requesterId null) and one from the application. */
    private SubmitOutcome submitWithConfirmation(SubmitActivityRegistrationRequest request, Long requesterId) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        repository.lock(request.contactEmail());
        // UC-001 BR-005: At most 3 unconfirmed requests per address; a further one shows the same thanks.
        if (repository.countUnconfirmedSentAfter(request.contactEmail(), now.minus(CONFIRMATION_VALIDITY))
                >= MAX_UNCONFIRMED_PER_ADDRESS) {
            return SubmitOutcome.CONFIRMATION_SENT;
        }
        ConfirmationToken token = ConfirmationToken.generate();
        // UC-001 BR-003: The link expires exactly 7 days after the hand-over, in whole seconds.
        OffsetDateTime handoverAt = now.truncatedTo(ChronoUnit.SECONDS);
        try {
            confirmationMailer.sendConfirmation(request.contactEmail(), request.activityName(), token.token(),
                    handoverAt.plus(CONFIRMATION_VALIDITY));
        }
        catch (MailException ex) {
            // UC-001 A4: nothing is stored when the Email Service does not accept the email
            LOG.warn("Confirmation email of an Activity Registration Request was not sent", ex);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return SubmitOutcome.CONFIRMATION_NOT_SENT;
        }
        repository.insertUnconfirmed(request, requesterId, token.hash(), handoverAt, now);
        return SubmitOutcome.CONFIRMATION_SENT;
    }

    /**
     * UC-001 steps 6–7: confirms the contact email address through the link; A3 when the link is expired,
     * used or unknown.
     * @return whether the request is now pending
     */
    @Transactional
    public boolean confirm(String token) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        // UC-001 BR-003: The link is single-use and valid only before its expiry moment.
        return repository.confirm(ConfirmationToken.hash(token), now.minus(CONFIRMATION_VALIDITY), now);
    }

    /**
     * UC-002 step 2: every pending request, public and in the application alike, the longest waiting first;
     * A3 when the list is empty.
     */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    public List<PendingActivityRegistrationRequest> pending() {
        return repository.findPending();
    }

    /**
     * UC-002 steps 5–7: approves the request, creates its Activity in status Preparation and sends the decision.
     * @throws RequestAlreadyDecidedException BR-003, when the request is no longer pending
     */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    @Transactional
    public RegistrationDecision approve(long requestId, @NotBlank @Size(max = 1000) String explanation,
            long platformHostId) {
        return decide(requestId, true, explanation, platformHostId);
    }

    /**
     * UC-002 A1: rejects the request without creating an Activity and sends the decision.
     * @throws RequestAlreadyDecidedException BR-003, when the request is no longer pending
     */
    @PreAuthorize("hasRole('PLATFORM_HOST')")
    @Transactional
    public RegistrationDecision reject(long requestId, @NotBlank @Size(max = 1000) String explanation,
            long platformHostId) {
        return decide(requestId, false, explanation, platformHostId);
    }

    // UC-002 BR-001: Every approval and rejection carries an explanation (@NotBlank, A2).
    private RegistrationDecision decide(long requestId, boolean approve, String explanation, long platformHostId) {
        String reason = explanation.strip();
        OffsetDateTime now = OffsetDateTime.now(clock);
        PendingActivityRegistrationRequest request = repository.findPending(requestId)
                .orElseThrow(() -> new RequestAlreadyDecidedException(requestId));
        // UC-002 BR-003: A request is decided once.
        if (!repository.decide(requestId, approve ? ActivityRegistrationRequestRepository.APPROVED
                : ActivityRegistrationRequestRepository.REJECTED, reason, platformHostId, now)) {
            throw new RequestAlreadyDecidedException(requestId);
        }
        UUID activityPublicId = null;
        if (approve) {
            // UC-002 step 6: the Activity in status Preparation from the details of the request
            activityPublicId = activityService.createFromRequest(requestId, request.activityName(), request.location(),
                    request.plannedStartDate(), request.plannedEndDate(), now).publicId();
        }
        Long notificationId = null;
        // UC-002 BR-005: Only a request submitted in the application, with its Requester's User Account, leads to
        // a notification; a public request never does.
        // UC-002 step 7: no notification for a Requester whose User Account is Deleted (UC-042).
        if (request.requesterId() != null && userAccountRepository.findById(request.requesterId())
                .filter(account -> account.status() != UserAccountStatus.DELETED).isPresent()) {
            notificationId = notificationRepository.insertAcknowledgement(request.requesterId(),
                    NotificationType.REGISTRATION_DECISION,
                    decisionMailer.notification(request.activityName(), approve, reason),
                    notificationRepository.nextGroup(), now);
        }
        boolean emailSent;
        try {
            decisionMailer.sendDecision(request.contactEmail(), request.activityName(), approve, reason);
            emailSent = true;
        }
        catch (MailException ex) {
            // UC-002 A4: the decision, the Activity and the notification stay when the email is not accepted
            LOG.warn("Decision email of an Activity Registration Request was not sent", ex);
            emailSent = false;
        }
        if (emailSent && notificationId != null) {
            notificationRepository.markEmailSent(notificationId, OffsetDateTime.now(clock));
        }
        return new RegistrationDecision(approve, request.activityName(), activityPublicId, request.contactEmail(),
                emailSent);
    }
}
