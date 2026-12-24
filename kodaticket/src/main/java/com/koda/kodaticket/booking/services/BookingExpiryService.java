package com.koda.kodaticket.booking.services;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaticket.booking.repositories.BookingExtensionRepository;
import com.koda.kodaticket.booking.repositories.BookingRepository;
import com.koda.kodaticket.showtime.services.ShowtimeSeatService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingExpiryService {
    private final BookingRepository bookingRepository;
    private final ShowtimeSeatService showtimeSeatService;
    private final BookingExtensionRepository bookingExtensionRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean expireOne(long id) {
        var booking = bookingRepository.lockById(id).orElse(null);

        if (booking == null) {
            return false;
        }

        if (!booking.expireIfDue(Instant.now())) {
            return false;
        }

        List<Long> seatIds = booking.getItems().stream().map(item -> item.getShowtimeSeat().getId()).toList();
        showtimeSeatService.releaseSeats(booking.getShowtime().getId(), seatIds);

        bookingExtensionRepository.findByBookingId(id)
                .ifPresent(extension -> {
                    if (extension.expiredIfPending()) {
                        log.info("EXTENSION_EXPIRED bookingId={}", id);
                    }
                });

        log.info("BOOKING_EXPIRED bookingId={} releasedSeats={}", id, seatIds.size());
        return true;
    }
    // @Transactional
    // public void expireOne(long bookingId) {
    // Booking booking =
    // bookingRepository.findWithDetailsById(bookingId).orElse(null);
    // if (booking == null) {
    // return;
    // }

    // if (!booking.isExpired(Instant.now())) {
    // return;
    // }

    // booking.updateStatus(BookingStatus.EXPIRED);

    // for (BookingItem item : booking.getItems()) {
    // if (item.getShowtimeSeat().getStatus() == ShowtimeSeatStatus.HELD) {
    // item.getShowtimeSeat().updateStatus(ShowtimeSeatStatus.AVAILABLE);
    // }
    // }
    // }

}
