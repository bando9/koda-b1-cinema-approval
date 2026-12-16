package com.koda.kodaticket.cinema.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaticket.cinema.models.Cinema;

public interface CinemaRepository extends JpaRepository<Cinema, Long> {

    Page<Cinema> findByCityIgnoreCase(String city, Pageable pageable);

    Page<Cinema> findByNameContainingIgnoreCaseOrCityContainingIgnoreCase(String name, String city, Pageable pageable);

    boolean existsByNameIgnoreCaseAndCityIgnoreCase(String name, String city);
}
