package com.koda.kodaticket.notification.listeners;

import org.springframework.context.event.EventListener;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.koda.kodaticket.booking.events.BookingExtensionDecided;
import com.koda.kodaticket.notification.dtos.NotificationRequest;
import com.koda.kodaticket.notification.models.BookingNotification;
import com.koda.kodaticket.notification.repositories.BookingNotificationRepository;
import com.koda.kodaticket.notification.workers.NotificationWorker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExtensionDecisionListener {
    private final BookingNotificationRepository notificationRepository;
    private final NotificationWorker worker;

    private NotificationRequest toRequest(
            BookingExtensionDecided event) {
        String template = switch (event.status()) {
            case APPROVED -> "BOOKING_EXTENTION_APPROVED";
            case REJECTED -> "BOOKING_EXTENTION_REJECTED";
            default -> throw new IllegalArgumentException("Status bukan approve");
        };

        return new NotificationRequest(
                event.eventId(),
                "USER-" + event.ownerId(),
                template);
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void recordPending(
            BookingExtensionDecided event) {
        var notification = new BookingNotification(
                event.bookingId(),
                toRequest(event));

        notificationRepository.save(notification);

        log.info("EXTENTION_NOTIFICATION_PENDING event={} extention={}", event.eventId(), event.extensionId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void afterCommit(
            BookingExtensionDecided event) {
        log.info(
                "EXTENTION_COMMITTED event={} status={}",
                event.eventId(),
                event.status());

        try {
            worker.send(toRequest(event));
        } catch (TaskRejectedException ex) {
            log.error(
                    "SUBMIT_REJECTED event={} status=PENDING",
                    event.eventId());
        }
    }

    public void afterRollback(
            BookingExtensionDecided event) {
        log.info(
                "EXTENTION_ROLLBACK event={}",
                event.eventId());
    }

}
