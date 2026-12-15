package com.koda.kodaticket.movie.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaticket.movie.models.Movie;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    @Override
    @EntityGraph(attributePaths = "categories")
    List<Movie> findAll();

    @Override
    @EntityGraph(attributePaths = "categories")
    Optional<Movie> findById(Long id);

    boolean existsByTitleIgnoreCase(String title);
}
