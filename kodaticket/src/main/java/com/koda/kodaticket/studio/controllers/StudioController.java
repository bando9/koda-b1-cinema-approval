package com.koda.kodaticket.studio.controllers;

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

import com.koda.kodaticket.studio.dtos.StudioRequest;
import com.koda.kodaticket.studio.dtos.StudioResponse;
import com.koda.kodaticket.studio.exception.ResourceNotFoundException;
import com.koda.kodaticket.studio.services.StudioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("/api/v1/studios")
@Tag(name = "Studios", description = "Studio Management API")
@RequiredArgsConstructor
public class StudioController {

    private final StudioService studioService;

    @Operation(summary = "Get all studios", description = "Get all studios with pagination and filtering")
    @GetMapping
    public ResponseEntity<Page<StudioResponse>> findAll(
            @Parameter(description = "Filter by Cinema ID", example = "1") @RequestParam(required = false) @Positive Long cinemaId,
            @Parameter(description = "Filter by studio type (e.g., REGULAR, IMAX, PREMIERE)", example = "IMAX") @RequestParam(required = false) String studioType,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(studioService.findAll(cinemaId, studioType, pageable));
    }

    @Operation(summary = "Get studio by ID")
    @GetMapping("/{id}")
    public ResponseEntity<StudioResponse> findById(
            @PathVariable @Positive(message = "Studio ID must be greater than 0") long id) {
        return studioService.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Studio not found with id: " + id));
    }

    @Operation(summary = "Create a new studio")
    @PostMapping
    public ResponseEntity<StudioResponse> create(@Valid @RequestBody StudioRequest request) {
        StudioResponse created = studioService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Update an existing studio")
    @PutMapping("/{id}")
    public ResponseEntity<StudioResponse> update(
            @PathVariable @Positive(message = "Studio ID must be greater than 0") long id,
            @Valid @RequestBody StudioRequest request) {
        return studioService.update(id, request)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Studio not found with id: " + id));
    }

    @Operation(summary = "Delete a studio")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable @Positive(message = "Studio ID must be greater than 0") long id) {
        if (!studioService.delete(id)) {
            throw new ResourceNotFoundException("Studio not found with id: " + id);
        }
        return ResponseEntity.noContent().build();
    }
}