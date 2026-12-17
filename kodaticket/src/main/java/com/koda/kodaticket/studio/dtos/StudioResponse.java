package com.koda.kodaticket.studio.dtos;

import java.time.Instant;

import com.koda.kodaticket.studio.models.Studio;

public record StudioResponse(
        Long id,
        Long cinemaId,
        String cinemaName,
        String name,
        String studioType,
        int capacity,
        Instant createdAt,
        Instant updatedAt) {
    public static StudioResponse from(Studio studio) {
        return new StudioResponse(
                studio.getId(),
                studio.getCinema().getId(),
                studio.getCinema().getName(),
                studio.getName(),
                studio.getStudioType(),
                studio.getCapacity(),
                studio.getCreatedAt(),
                studio.getUpdatedAt());
    }
}
