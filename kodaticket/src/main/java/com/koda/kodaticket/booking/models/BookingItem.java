package com.koda.kodaticket.booking.models;

import java.math.BigDecimal;
import java.time.Instant;

import com.koda.kodaticket.showtime.models.ShowtimeSeat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

@Entity
@Getter
@Table(name = "booking_items", uniqueConstraints = @UniqueConstraint(name = "uk_booking_item_booking_seat", columnNames = {
        "booking_id, showtime_seat_id" }))
public class BookingItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "showtime_seat_id", nullable = false)
    private ShowtimeSeat showtimeSeat;

    @Column(name = "price", nullable = false, precision = 14, scale = 2)
    private BigDecimal price;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public BookingItem(ShowtimeSeat showtimeSeat, BigDecimal price) {
        this.showtimeSeat = showtimeSeat;
        this.price = price;
        this.createdAt = Instant.now();
    }

    public void assignBooking(Booking booking) {
        this.booking = booking;
    }
}
