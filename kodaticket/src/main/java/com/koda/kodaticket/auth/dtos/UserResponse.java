package com.koda.kodaticket.auth.dtos;

import java.util.List;

import com.koda.kodaticket.auth.models.AppUser;

public record UserResponse(
        Long id, String email,
        List<String> roles) {
    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getEmail(), user.roleCodes());
    }
}
