package com.koda.kodaticket.movie.controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.koda.kodaticket.movie.dtos.MovieRequest;
import com.koda.kodaticket.movie.dtos.MovieResponse;
import com.koda.kodaticket.movie.exceptions.MovieNotFoundException;
import com.koda.kodaticket.movie.services.MovieService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/movies")
@Tag(name = "Movie", description = "Movie Management API")
@RequiredArgsConstructor
public class MovieController {
    private final MovieService service;

    @GetMapping
    @Operation(summary = "Get all movies", description = "Retrieves a list of all movies along with their associated genre categories.")
    public ResponseEntity<List<MovieResponse>> findAll(

    ) {
        var movies = service.findAll();
        var responses = movies.stream().map(MovieResponse::from).toList();
        return ResponseEntity.ok(responses);
    }

    @Operation(summary = "Get movie by ID", description = "Retrieves detailed information of a specific movie based on its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movie found"),
            @ApiResponse(responseCode = "400", description = "Invalid movie ID supplied"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> findById(
            @Parameter(description = "ID of the movie to retrieve", example = "1") @PathVariable @Positive(message = "Movie ID must be greater than 0") long id) {
        return service.findById(id)
                .map(MovieResponse::from)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + id));
    }

    @Operation(summary = "Create a new movie", description = "Creates a new movie entry and assigns one or more genre categories to it.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Movie successfully created"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid category IDs provided")
    })
    @PostMapping
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody MovieRequest request) {
        var created = service.create(request);
        var response = MovieResponse.from(created);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Update an existing movie", description = "Updates movie details and replaces its assigned genre categories using Dirty Checking.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movie successfully updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid IDs supplied"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<MovieResponse> update(
            @Parameter(description = "ID of the movie to update", example = "1") @PathVariable @Positive(message = "Movie ID must be greater than 0") long id,
            @Valid @RequestBody MovieRequest request) {
        return service.update(id, request)
                .map(MovieResponse::from)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + id));
    }

    @Operation(summary = "Delete a movie", description = "Deletes a movie by ID and removes its associations in movie_categories.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Movie successfully deleted"),
            @ApiResponse(responseCode = "400", description = "Invalid movie ID supplied"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID of the movie to delete", example = "1") @PathVariable @Positive(message = "Movie ID must be greater than 0") long id) {
        if (!service.delete(id)) {
            throw new MovieNotFoundException("Movie not found with id: " + id);
        }
        return ResponseEntity.noContent().build();
    }

}
