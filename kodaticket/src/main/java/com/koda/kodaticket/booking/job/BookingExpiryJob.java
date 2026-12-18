package com.koda.kodaticket.booking.job;

import java.time.Instant;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.koda.kodaticket.booking.enums.BookingStatus;
import com.koda.kodaticket.booking.repositories.BookingRepository;
import com.koda.kodaticket.booking.services.BookingExpiryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@ConditionalOnProperty(name = "kodaticket.booking.job-enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
@Slf4j
public class BookingExpiryJob {
    private final BookingRepository bookingRepository;
    private final BookingExpiryService bookingExpiryService;

    @Scheduled(fixedDelayString = "${kodaticket.booking.delay-ms:15000}")
    public void runBulk() {
        var ids = bookingRepository.findDueIds(
                BookingStatus.PENDING, Instant.now(), PageRequest.of(0, 50));

        for (long id : ids) {
            try {
                bookingExpiryService.expireOne(id);
            } catch (RuntimeException e) {
                log.error("failed to reservation id={}", id, e.getClass().getSimpleName());
            }
        }
    }
}
