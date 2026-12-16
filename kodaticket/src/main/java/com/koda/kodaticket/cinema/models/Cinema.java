package com.koda.kodaticket.cinema.models;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.koda.kodaticket.studio.models.Studio;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "cinemas", uniqueConstraints = @UniqueConstraint(name = "uk_cinemas_name_city", columnNames = { "name",
        "city" }))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Cinema {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String address;

    @OneToMany(mappedBy = "cinema", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Studio> studios = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Cinema(String name, String city, String address) {
        this.name = name;
        this.city = city;
        this.address = address;
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void updateDetails(String name, String city, String address) {
        this.name = name;
        this.city = city;
        this.address = address;
        this.updatedAt = Instant.now();
    }

    public void addStudio(Studio studio) {
        studios.add(studio);
        studio.assignCinema(this);
    }
}
