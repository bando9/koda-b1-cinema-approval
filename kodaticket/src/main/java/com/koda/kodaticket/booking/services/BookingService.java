package com.koda.kodaticket.booking.services;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaticket.auth.models.AppUser;
import com.koda.kodaticket.auth.repositories.AppUserRepository;
import com.koda.kodaticket.booking.dtos.BookingRequest;
import com.koda.kodaticket.booking.dtos.BookingResponse;
import com.koda.kodaticket.booking.events.BookingHeld;
import com.koda.kodaticket.booking.models.Booking;
import com.koda.kodaticket.booking.models.BookingItem;
import com.koda.kodaticket.booking.repositories.BookingRepository;
import com.koda.kodaticket.booking.security.CurrentAccount;
import com.koda.kodaticket.showtime.models.Showtime;
import com.koda.kodaticket.showtime.models.ShowtimeSeat;
import com.koda.kodaticket.showtime.repositories.ShowtimeRepository;
import com.koda.kodaticket.showtime.services.ShowtimeSeatService;
import com.koda.kodaticket.studio.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class BookingService {
    private static final Duration HOLD_TIME = Duration.ofMinutes(10);
    private final ApplicationEventPublisher publisher;
    private final CurrentAccount currentAccount;
    private final ShowtimeRepository showtimeRepository;
    private final ShowtimeSeatService showtimeSeatService;
    private final BookingRepository bookingRepository;
    private final AppUserRepository userRepository;

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public BookingResponse reserve(BookingRequest request) {
        long ownerId = currentAccount.requireAny("CUSTOMER");
        AppUser user = userRepository.getReferenceById(ownerId);
        Showtime showtime = showtimeRepository.findWithDetailsById(request.showtimeId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Showtime not found with id: " + request.showtimeId()));
        ;

        List<ShowtimeSeat> heldSeats = showtimeSeatService.holdSeats(showtime.getId(), request.showtimeSeatIds());

        BigDecimal totalAmount = showtime.getPrice().multiply(BigDecimal.valueOf(heldSeats.size()));

        Instant deadline = Instant.now().plus(HOLD_TIME).truncatedTo(ChronoUnit.MILLIS);
        String bookingCode = "KODA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Booking booking = new Booking(user, showtime, bookingCode, totalAmount, deadline);

        for (ShowtimeSeat seat : heldSeats) {
            booking.addItem(new BookingItem(seat, showtime.getPrice()));
        }

        Booking saved = bookingRepository.save(booking);

        String eventId = "EVT-" + UUID.randomUUID().toString().toUpperCase(Locale.ROOT);
        var event = new BookingHeld(eventId, saved.getId(), ownerId);
        publisher.publishEvent(event);

        return BookingResponse.from(saved);
    };

    @Transactional(readOnly = true)
    public BookingResponse findMine(long id) {
        long ownerId = currentAccount.requireAny("CUSTOMER");
        return bookingRepository.findByIdAndUserId(id, ownerId)
                .map(BookingResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
    }

}
