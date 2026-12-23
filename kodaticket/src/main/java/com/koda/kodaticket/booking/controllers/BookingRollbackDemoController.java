package com.koda.kodaticket.booking.controllers;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodaticket.notification.clients.NotificationClient;
import com.koda.kodaticket.notification.dtos.NotificationRequest;
import com.koda.kodaticket.notification.dtos.NotificationStatus;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;

@Profile("dev")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/bookings")
public class BookingRollbackDemoController {
    private final NotificationClient client;

    @GetMapping("/{eventId}")
    public NotificationStatus status(
            @PathVariable("eventId") @Pattern(regexp = "EVT-[A-Z0-9]{1,48}") String eventId) {
        return client.geStatus(eventId);
    }

    @PostMapping
    public ResponseEntity<Void> send(
            @Valid @RequestBody NotificationRequest body) {
        client.send(body);
        return ResponseEntity.accepted().build();
    }
}
