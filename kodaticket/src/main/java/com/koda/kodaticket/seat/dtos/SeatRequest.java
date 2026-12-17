package com.koda.kodaticket.seat.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SeatRequest(
        @NotBlank(message = "Seat number must not be blank") @Size(max = 10, message = "Seat number must not exceed 10 characters") String seatNumber,

        @NotBlank(message = "Seat type must not be blank") @Size(max = 30, message = "Seat type must not exceed 30 characters") String seatType,

        Boolean available) {

}
