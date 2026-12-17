package com.koda.kodaticket.auth.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Email @Size(max = 200) String email,
        @NotBlank @Size(min = 15, max = 128) String password) {
    @Override
    public String toString() {
        return "RegisterRequest[disembunyikan]";
    }
}
