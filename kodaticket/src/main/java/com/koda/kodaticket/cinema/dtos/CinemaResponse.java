package com.koda.kodaticket.cinema.dtos;

import java.time.Instant;

import com.koda.kodaticket.cinema.models.Cinema;

public record CinemaResponse(
        Long id,
        String name,
        String city,
        String address,
        Instant createdAt,
        Instant updatedAt) {
    public static CinemaResponse from(Cinema cinema) {
        return new CinemaResponse(
                cinema.getId(),
                cinema.getName(),
                cinema.getCity(),
                cinema.getAddress(),
                cinema.getCreatedAt(),
                cinema.getUpdatedAt());
    }

}
