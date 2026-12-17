package com.koda.kodaticket.seat.dtos;

import java.time.Instant;

import com.koda.kodaticket.seat.models.Seat;

public record SeatResponse(
        Long id,
        Long studioId,
        String seatNumber,
        String seatType,
        boolean available,
        Instant createdAt

) {
    public static SeatResponse from(Seat seat) {
        return new SeatResponse(
                seat.getId(),
                seat.getStudio().getId(), // Aman tanpa query tambahan karena FK studio_id sudah ada di proxy Studio
                seat.getSeatNumber(),
                seat.getSeatType(),
                seat.isAvailable(),
                seat.getCreatedAt());
    }
}
