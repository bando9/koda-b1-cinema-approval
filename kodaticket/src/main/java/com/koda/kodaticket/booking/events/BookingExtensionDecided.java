package com.koda.kodaticket.booking.events;

import com.koda.kodaticket.booking.enums.ExtensionStatus;

public record BookingExtensionDecided(
                String eventId,
                long extensionId,
                long bookingId,
                long ownerId,
                ExtensionStatus status) {

}
