package com.koda.kodaticket.showtime.models;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.koda.kodaticket.movie.models.Movie;
import com.koda.kodaticket.showtime.enums.ShowtimeStatus;
import com.koda.kodaticket.studio.models.Studio;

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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "showtimes")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Showtime {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "studio_id", nullable = false)
    private Studio studio;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30)
    private ShowtimeStatus status;

    @Column(name = "price", nullable = false, precision = 14, scale = 2)
    private BigDecimal price;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "showtime")
    private List<ShowtimeSeat> showtimeSeats = new ArrayList<>();

    public Showtime(Movie movie, Studio studio, Instant startTime, Instant endTime, BigDecimal price) {
        Instant now = Instant.now();
        this.movie = movie;
        this.studio = studio;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = ShowtimeStatus.SCHEDULED;
        this.price = price;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void updateStatus(ShowtimeStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();

    }

    public void addShowtimeSeat(ShowtimeSeat showtimeSeat) {
        this.showtimeSeats.add(showtimeSeat);
        showtimeSeat.assignShowtime(this);
    }

}
