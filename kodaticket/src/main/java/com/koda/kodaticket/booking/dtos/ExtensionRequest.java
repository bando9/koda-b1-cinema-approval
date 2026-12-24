package com.koda.kodaticket.booking.dtos;

import jakarta.validation.constraints.NotBlank;

public record ExtensionRequest(
        @NotBlank(message = "reason must not empty") String reason) {

}
