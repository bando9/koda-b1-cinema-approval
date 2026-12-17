package com.koda.kodaticket.auth.dtos;

public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn) {
    @Override
    public String toString() {
        return "TokenResponse[disembunyikan]";
    }
}
