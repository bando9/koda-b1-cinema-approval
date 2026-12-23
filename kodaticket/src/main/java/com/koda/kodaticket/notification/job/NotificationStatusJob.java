package com.koda.kodaticket.notification.job;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.koda.kodaticket.notification.clients.NotificationClient;
import com.koda.kodaticket.notification.enums.NotificationState;
import com.koda.kodaticket.notification.exception.NotificationException;
import com.koda.kodaticket.notification.models.BookingNotification;
import com.koda.kodaticket.notification.repositories.BookingNotificationRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "kodaticket.notification.status-job-enabled", havingValue = "true", matchIfMissing = true)
public class NotificationStatusJob {
    private final BookingNotificationRepository notificationRepository;
    private final NotificationClient client;
    private long lastId = 0;

    private List<BookingNotification> nextBatch() {
        var rows = notificationRepository.findTop10ByStatusAndIdGreaterThanOrderByIdAsc(
                NotificationState.UNKNOWN,
                lastId);

        if (rows.isEmpty() && lastId > 0) {
            lastId = 0L;
            rows = notificationRepository.findTop10ByStatusAndIdGreaterThanOrderByIdAsc(
                    NotificationState.UNKNOWN, lastId);

        }
        return rows;
    }

    private void reconcile(String eventId) {
        var remote = client.geStatus(eventId);
        if (!"QUEUED".equals(remote.status())) {
            log.warn("UNCONFIRMED event={}", eventId);
        }

        int changed = notificationRepository.changeStatus(
                eventId,
                NotificationState.UNKNOWN,
                NotificationState.QUEUED);

        if (changed == 1) {
            log.info("RECONCILED event={} UNKNOWN -> QUEUED", eventId);
        }

    }

    @Scheduled(initialDelayString = "${kodaticket.notification.status-delay-ms:5000}", fixedDelayString = "${kodaticket.notification.status-delay-ms:5000}")
    public void runBatch() {
        for (var row : nextBatch()) {
            lastId = row.getId();
            try {
                reconcile(row.getEventId());
            } catch (NotificationException e) {
                log.warn("CHECK_FAILED event={} http={}", row.getEventId(), e.getStatus().value());
            } catch (RuntimeException e) {
                log.error("JOB_ERROR event={} type={}", row.getEventId(), e.getClass().getSimpleName());
            }
        }
    }
}
