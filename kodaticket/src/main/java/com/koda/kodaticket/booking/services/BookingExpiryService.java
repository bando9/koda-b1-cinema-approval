package com.koda.kodaticket.booking.services;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaticket.booking.enums.BookingStatus;
import com.koda.kodaticket.booking.models.Booking;
import com.koda.kodaticket.booking.models.BookingItem;
import com.koda.kodaticket.booking.repositories.BookingRepository;
import com.koda.kodaticket.showtime.enums.ShowtimeSeatStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingExpiryService {
    private final BookingRepository bookingRepository;

    @Transactional
    public void expireOne(long bookingId) {
        Booking booking = bookingRepository.findWithDetailsById(bookingId).orElse(null);
        if (booking == null) {
            return;
        }

        if (!booking.isExpired(Instant.now())) {
            return;
        }

        booking.updateStatus(BookingStatus.EXPIRED);

        for (BookingItem item : booking.getItems()) {
            if (item.getShowtimeSeat().getStatus() == ShowtimeSeatStatus.HELD) {
                item.getShowtimeSeat().updateStatus(ShowtimeSeatStatus.AVAILABLE);
            }
        }
    }
}
