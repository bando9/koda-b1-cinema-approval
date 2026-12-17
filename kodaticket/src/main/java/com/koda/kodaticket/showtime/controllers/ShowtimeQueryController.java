package com.koda.kodaticket.showtime.controllers;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodaticket.common.dtos.PageResponse;
import com.koda.kodaticket.showtime.dtos.ShowtimeSeatProjection;
import com.koda.kodaticket.showtime.dtos.ShowtimeSummaryProjection;
import com.koda.kodaticket.showtime.enums.ShowtimeSeatStatus;
import com.koda.kodaticket.showtime.enums.ShowtimeStatus;
import com.koda.kodaticket.showtime.services.ShowtimeQueryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

@Validated
@Tag(name = "Showtime Query", description = "Showtime with filtering, sorting, and pagination")
@RestController
@RequestMapping("/api/v1/showtimes")
@RequiredArgsConstructor
public class ShowtimeQueryController {
    private final ShowtimeQueryService service;

    @Operation(summary = "Find showtimes by movie")
    @GetMapping("/by-movie/{movieId}")
    public PageResponse<ShowtimeSummaryProjection> findByMovie(
            @PathVariable("movieId") @Positive long movieId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.findByMovie(movieId, page, size);
    }

    @Operation(summary = "Search showtimes with filtering and sorting")
    @GetMapping("/search")
    public PageResponse<ShowtimeSummaryProjection> search(
            @RequestParam(name = "keyword", defaultValue = "") @Size(max = 120) String keyword,
            @RequestParam(name = "movieId", defaultValue = "0") @PositiveOrZero long movieId,
            @RequestParam(name = "studioId", defaultValue = "0") @PositiveOrZero long studioId,
            @RequestParam(name = "status", required = false) ShowtimeStatus status,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(name = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(name = "direction", defaultValue = "ASC") Sort.Direction direction) {
        return service.search(keyword, movieId, studioId, status, page, size, sortBy, direction);
    }

    @Operation(summary = "Get seat availability for a showtime")
    @GetMapping("/{showtimeId}/seats")
    public ResponseEntity<List<ShowtimeSeatProjection>> findSeats(
            @PathVariable @Positive long showtimeId,
            @RequestParam(name = "status", required = false) ShowtimeSeatStatus status) {
        return ResponseEntity.ok(service.findSeats(showtimeId, status));
    }
}
