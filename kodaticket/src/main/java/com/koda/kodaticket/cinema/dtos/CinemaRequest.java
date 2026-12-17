package com.koda.kodaticket.cinema.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CinemaRequest(
        @NotBlank(message = "Cinema name must not be blank") @Size(max = 150, message = "Cinema name must not exceed 150 characters") String name,

        @NotBlank(message = "City must not be blank") @Size(max = 100, message = "City must not exceed 100 characters") String city,

        @NotBlank(message = "Address must not be blank") String address) {

}
