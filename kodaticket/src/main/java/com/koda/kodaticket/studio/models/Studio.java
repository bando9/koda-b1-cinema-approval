package com.koda.kodaticket.studio.models;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.koda.kodaticket.cinema.models.Cinema;
import com.koda.kodaticket.seat.models.Seat;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "studios", uniqueConstraints = @UniqueConstraint(name = "uk_studios_cinema_name", columnNames = {
        "cinema_id", "name" }))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Studio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cinema_id", nullable = false)
    private Cinema cinema;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "studio_type", nullable = false, length = 50)
    private String studioType;

    @Column(nullable = false)
    private int capacity;

    @OneToMany(mappedBy = "studio", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Seat> seats = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Studio(Cinema cinema, String name, String studioType, int capacity) {
        this.cinema = cinema;
        this.name = name;
        this.studioType = studioType;
        this.capacity = capacity;
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void updateDetails(String name, String studioType, int capacity) {
        this.name = name;
        this.studioType = studioType;
        this.capacity = capacity;
        this.updatedAt = Instant.now();
    }

    public void assignCinema(Cinema cinema) {
        this.cinema = cinema;
    }

    public void addSeat(Seat seat) {
        seats.add(seat);
        seat.assignStudio(this);
    }
}
