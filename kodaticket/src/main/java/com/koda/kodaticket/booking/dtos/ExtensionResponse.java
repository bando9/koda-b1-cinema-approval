package com.koda.kodaticket.booking.dtos;

import java.time.Instant;

import com.koda.kodaticket.booking.enums.BookingStatus;
import com.koda.kodaticket.booking.enums.ExtensionStatus;
import com.koda.kodaticket.booking.models.Booking;
import com.koda.kodaticket.booking.models.BookingExtension;

public record ExtensionResponse(
        long id,
        long reservationId,
        long requestedBy,
        String requestReason,
        ExtensionStatus status,
        Instant requestedAt,
        Long decidedBy,
        Instant decidedAt,
        String rejectionReason,
        Instant originalExpiresAt,
        Instant approvedExpiresAt,
        BookingStatus bookingStatus,
        Instant expiresAt) {
    public static ExtensionResponse from(
            BookingExtension extension,
            Booking booking) {
        return new ExtensionResponse(
                extension.getId(),
                extension.getBookingId(),
                extension.getRequestedBy(),
                extension.getRequestReason(),
                extension.getStatus(),
                extension.getRequestedAt(),
                extension.getDecidedBy(),
                extension.getDecidedAt(),
                extension.getRejectionReason(),
                extension.getOriginalExpiresAt(),
                extension.getApprovedExpiresAt(),
                booking.getStatus(),
                booking.getExpiresAt());
    }

}
