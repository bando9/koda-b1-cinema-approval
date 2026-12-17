package com.koda.kodaticket.studio.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record StudioRequest(
        @NotNull(message = "Cinema ID is required") @Positive(message = "Cinema ID must be greater than 0") Long cinemaId,

        @NotBlank(message = "Studio name must not be blank") @Size(max = 100, message = "Studio name must not exceed 100 characters") String name,

        @NotBlank(message = "Studio type must not be blank") @Size(max = 50, message = "Studio type must not exceed 50 characters") String studioType,

        @Positive(message = "Capacity must be greater than 0") int capacity) {

}
