package com.koda.kodaticket.booking.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaticket.booking.models.BookingItem;

public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {
    List<BookingItem> findByBookingId(Long BookingId);
}
