package com.koda.kodaticket.seat.dtos;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record BulkSeatRequest(
        @NotEmpty(message = "Seats list must not be empty") List<@Valid SeatRequest> seats) {

}
