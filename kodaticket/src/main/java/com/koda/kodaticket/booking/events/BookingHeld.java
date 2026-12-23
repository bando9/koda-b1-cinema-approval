package com.koda.kodaticket.booking.events;

public record BookingHeld(
                String eventId,
                long bookingId,
                long ownerId) {

}
