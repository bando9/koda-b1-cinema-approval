package com.koda.kodaticket.booking.dtos;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BookingRequest(
        @NotNull(message = "id required") @Positive(message = "id must be greater than 0") Long showtimeId,
        @NotEmpty List<@Positive(message = "id must be greater than 0") Long> showtimeSeatIds) {

}
