package com.koda.kodaticket.movie.dtos;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MovieRequest(
                @NotBlank(message = "Title must not be blank") @Size(max = 255, message = "Title must not exceed 255 characters") String title,
                @Positive(message = "Duration must be greater than 0") int durationMinutes,
                @NotNull(message = "Release date is required") LocalDate releaseDate,
                @NotBlank(message = "Rating is required") @Size(max = 20, message = "Rating must not exceed 20 characters") String rating,
                @NotEmpty(message = "At least one category ID is required") Set<@NotNull @Positive Long> categoryIds) {

}
