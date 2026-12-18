package com.koda.kodaticket.booking.dtos;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.koda.kodaticket.booking.enums.BookingStatus;
import com.koda.kodaticket.booking.models.Booking;

public record BookingResponse(
        Long id,
        String bookingCode,
        Long showtimeId,
        BigDecimal totalAmount,
        BookingStatus status,
        Instant expiresAt,
        List<String> seatNumbers) {

    public static BookingResponse from(Booking booking) {
        List<String> seats = booking.getItems().stream()
                .map(item -> item.getShowtimeSeat().getSeat().getSeatNumber()).toList();
        return new BookingResponse(booking.getId(),
                booking.getBookingCode(),
                booking.getShowtime().getId(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getExpiresAt(),
                seats);
    }
}
