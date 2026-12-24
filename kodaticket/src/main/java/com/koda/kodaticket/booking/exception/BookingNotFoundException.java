package com.koda.kodaticket.booking.exception;

public class BookingNotFoundException extends RuntimeException {
    public BookingNotFoundException() {
        super("Reservasi tidak ditemukan");
    }
}
