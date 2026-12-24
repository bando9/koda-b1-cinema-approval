package com.koda.kodaticket.booking.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaticket.booking.models.BookingExtension;

public interface BookingExtensionRepository extends JpaRepository<BookingExtension, Long> {
    Optional<BookingExtension> findByBookingId(long bookingId);
}
