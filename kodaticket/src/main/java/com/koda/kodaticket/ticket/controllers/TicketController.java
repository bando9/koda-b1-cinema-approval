package com.koda.kodaticket.ticket.controllers;

import java.net.URI;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodaticket.ticket.dtos.CreateTicketRequest;
import com.koda.kodaticket.ticket.dtos.TicketPageResponse;
import com.koda.kodaticket.ticket.dtos.TicketResponse;
import com.koda.kodaticket.ticket.dtos.UpdateTicketRequest;
import com.koda.kodaticket.ticket.services.TicketService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/tickets")
@Tag(name = "Ticket", description = "Ticket Management API")
@RequiredArgsConstructor
public class TicketController {
        private final TicketService service;

        // public TicketController(TicketService service) {
        // this.service = service;
        // }

        @GetMapping
        @Operation(summary = "Get all tickets")
        public ResponseEntity<TicketPageResponse> findAll(
                        @RequestParam(defaultValue = "0") @PositiveOrZero long afterId,
                        @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
                var page = service.findPage(afterId, size);
                var response = TicketPageResponse.from(page);

                return ResponseEntity.ok(response);
                // return ResponseEntity.ok(service.findAll());
        }

        @ApiResponses({ @ApiResponse(responseCode = "200", description = "Ticket found"),
                        @ApiResponse(responseCode = "400", description = "Invalid ticket ID", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
                        @ApiResponse(responseCode = "404", description = "Ticket not found", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))

        })

        @GetMapping("/{id}")
        @Operation(summary = "Get ticket by ID", description = "Info ticket by ID")
        public ResponseEntity<TicketResponse> findById(@PathVariable long id) {
                if (id <= 0) {
                        return ResponseEntity.badRequest().build();
                }

                return ResponseEntity.of(
                                service.findById(id)
                                                .map(TicketResponse::from));
                // return ResponseEntity.of(service.findById(id).map(TicketDto.Response::from));
        }

        @PostMapping
        @Operation(summary = "Create new ticket")
        public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request) {

                var ticket = service.create(request.eventName(), request.price(), request.availableStock(),
                                request.priority(),
                                request.categoryId());

                URI location = UriComponentsBuilder
                                .fromPath("/api/v1/tickets/{id}")
                                .buildAndExpand(ticket.getId())
                                .toUri();

                return ResponseEntity.created(location).body(TicketResponse.from(ticket));
                // return
                // ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
        }

        @PutMapping("/{id}")
        @Operation(summary = "Update ticket by ID")
        public ResponseEntity<TicketResponse> update(
                        @PathVariable @Positive long id,
                        @Valid @RequestBody UpdateTicketRequest request) {

                return ResponseEntity.of(
                                service.update(id, request.eventName(), request.price(), request.availableStock(),
                                                request.status(),
                                                request.priority())
                                                .map(TicketResponse::from));
        }

        @DeleteMapping("/{id}")
        @Operation(summary = "Delete ticket by ID")
        public ResponseEntity<Void> delete(
                        @PathVariable @Positive long id) {
                boolean deleted = service.deletedById(id);

                return deleted
                                ? ResponseEntity.noContent().build()
                                : ResponseEntity.notFound().build();

        }

        // @ExceptionHandler(TicketRuleViolationException.class)
        // public ResponseEntity<Map<String, String>>
        // handleBusinessRule(TicketRuleViolationException e) {
        // return ResponseEntity
        // .status(422)
        // .body(Map.of("message", e.getMessage()));
        // }

}
