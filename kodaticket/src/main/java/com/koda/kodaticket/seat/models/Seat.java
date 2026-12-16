package com.koda.kodaticket.seat.models;

import java.time.Instant;

import com.koda.kodaticket.studio.models.Studio;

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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "seats", uniqueConstraints = @UniqueConstraint(name = "uk_seats_studio_seat_number", columnNames = {
        "studio_id", "seat_number" }))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "studio_id", nullable = false)
    private Studio studio;

    @Column(name = "seat_number", nullable = false, length = 10)
    private String seatNumber;

    @Column(name = "seat_type", nullable = false, length = 30)
    private String seatType;

    @Column(name = "is_available", nullable = false)
    private boolean available;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Seat(Studio studio, String seatNumber, String seatType, boolean available) {
        this.studio = studio;
        this.seatNumber = seatNumber;
        this.seatType = seatType;
        this.available = available;
        this.createdAt = Instant.now();
    }

    public void updateAvailability(boolean available) {
        this.available = available;
    }

    public void assignStudio(Studio studio) {
        this.studio = studio;
    }
}
