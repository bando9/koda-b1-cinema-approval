package com.koda.kodaticket.movie.dtos;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.koda.kodaticket.movie.models.Movie;

public record MovieResponse(
        Long id,
        String title,
        int durationMinutes,
        LocalDate releaseDate,
        String rating,
        List<CategorySummary> genres,
        Instant createdAt,
        Instant updatedAt) {
    public record CategorySummary(Long id, String name) {
    }

    public static MovieResponse from(Movie movie) {
        List<CategorySummary> genreList = movie.getCategories().stream()
                .map(c -> new CategorySummary(c.getId(), c.getName()))
                .toList();

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDurationMinutes(),
                movie.getReleaseDate(),
                movie.getRating(),
                genreList,
                movie.getCreatedAt(),
                movie.getUpdatedAt());
    }

}
