package com.koda.kodaticket.seat.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodaticket.seat.dtos.BulkSeatRequest;
import com.koda.kodaticket.seat.dtos.SeatRequest;
import com.koda.kodaticket.seat.dtos.SeatResponse;
import com.koda.kodaticket.seat.services.SeatService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("/api/v1/studios/{studioId}/seats")
@Tag(name = "Seats", description = "Endpoints for managing and filtering seats within a specific studio")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService seatService;

    @Operation(summary = "Get seats by studio", description = "Retrieves all seats in a studio, optionally filtered by seatType and availability.")
    @GetMapping
    public ResponseEntity<List<SeatResponse>> findByStudioId(
            @PathVariable @Positive(message = "Studio ID must be greater than 0") long studioId,
            @Parameter(description = "Filter by seat type (e.g., STANDARD, VIP)", example = "VIP") @RequestParam(required = false) String seatType,
            @Parameter(description = "Filter by availability status", example = "true") @RequestParam(required = false) Boolean available) {
        return ResponseEntity.ok(seatService.findByStudioId(studioId, seatType, available));
    }

    @Operation(summary = "Create a single seat in a studio")
    @PostMapping
    public ResponseEntity<SeatResponse> createSeat(
            @PathVariable @Positive(message = "Studio ID must be greater than 0") long studioId,
            @Valid @RequestBody SeatRequest request) {
        SeatResponse created = seatService.createSeat(studioId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Create multiple seats in a studio (bulk)")
    @PostMapping("/bulk")
    public ResponseEntity<List<SeatResponse>> createBulkSeats(
            @PathVariable @Positive(message = "Studio ID must be greater than 0") long studioId,
            @Valid @RequestBody BulkSeatRequest request) {
        List<SeatResponse> created = seatService.createBulkSeats(studioId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}