package com.koda.kodaticket.showtime.models;

import java.time.Instant;

import com.koda.kodaticket.seat.models.Seat;
import com.koda.kodaticket.showtime.enums.ShowtimeSeatStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "showtime_seats", uniqueConstraints = @UniqueConstraint(name = "uk_showtime_seats_showtime_seat", columnNames = {
        "showtime_id",
        "seat_id"
}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShowtimeSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "showtime_id", nullable = false)
    private Showtime showtime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ShowtimeSeatStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public ShowtimeSeat(Showtime showtime, Seat seat, ShowtimeSeatStatus status) {
        Instant now = Instant.now();
        this.showtime = showtime;
        this.seat = seat;
        this.status = status;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void updateStatus(ShowtimeSeatStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public void assignShowtime(Showtime showtime) {
        this.showtime = showtime;
    }
}
