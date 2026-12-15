package com.koda.kodaticket.movie.models;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import com.koda.kodaticket.category.models.Category;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "movies")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes;

    @Column(name = "release_date", nullable = false)
    private LocalDate releaseDate;

    @Column(nullable = false, length = 20)
    private String rating;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "movies_categories", joinColumns = @JoinColumn(name = "movie_id"), inverseJoinColumns = @JoinColumn(name = "category_id"))
    private Set<Category> categories = new HashSet<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Movie(String title, int durationMinutes, LocalDate releaseDate, String rating, Set<Category> categories) {
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.releaseDate = releaseDate;
        this.rating = rating;
        this.categories = new HashSet<>(categories);
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void updateDetails(String title, int durationMinutes, LocalDate releaseDate, String rating,
            Set<Category> newCategories) {
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.releaseDate = releaseDate;
        this.rating = rating;
        this.categories.clear();
        this.categories.addAll(newCategories);
        this.updatedAt = Instant.now();

    }

}
