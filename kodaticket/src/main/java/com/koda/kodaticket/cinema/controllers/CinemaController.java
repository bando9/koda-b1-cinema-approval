package com.koda.kodaticket.cinema.controllers;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.koda.kodaticket.cinema.dtos.CinemaRequest;
import com.koda.kodaticket.cinema.dtos.CinemaResponse;
import com.koda.kodaticket.cinema.services.CinemaService;
import com.koda.kodaticket.studio.exception.ResourceNotFoundException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("/api/v1/cinemas")
@Tag(name = "Cinemas", description = "Cinemas Management API")
@RequiredArgsConstructor
public class CinemaController {

    private final CinemaService cinemaService;

    @Operation(summary = "Get all cinemas with paginated", description = "Get all cinemas with pagination and filter by city")
    @GetMapping
    public ResponseEntity<Page<CinemaResponse>> findAll(
            @Parameter(description = "Filter by city name (case-insensitive)", example = "Semarang") @RequestParam(required = false) String city,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(cinemaService.findAll(city, pageable));
    }

    @Operation(summary = "Get cinema by ID")
    @GetMapping("/{id}")
    public ResponseEntity<CinemaResponse> findById(
            @PathVariable @Positive(message = "Cinema ID must be greater than 0") long id) {
        return cinemaService.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Cinema not found with id: " + id));
    }

    @Operation(summary = "Create a new cinema")
    @PostMapping
    public ResponseEntity<CinemaResponse> create(@Valid @RequestBody CinemaRequest request) {
        CinemaResponse created = cinemaService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Update an existing cinema")
    @PutMapping("/{id}")
    public ResponseEntity<CinemaResponse> update(
            @PathVariable @Positive(message = "Cinema ID must be greater than 0") long id,
            @Valid @RequestBody CinemaRequest request) {
        return cinemaService.update(id, request)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Cinema not found with id: " + id));
    }

    @Operation(summary = "Delete a cinema")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable @Positive(message = "Cinema ID must be greater than 0") long id) {
        if (!cinemaService.delete(id)) {
            throw new ResourceNotFoundException("Cinema not found with id: " + id);
        }
        return ResponseEntity.noContent().build();
    }
}