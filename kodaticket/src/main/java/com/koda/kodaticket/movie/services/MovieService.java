package com.koda.kodaticket.movie.services;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaticket.category.models.Category;
import com.koda.kodaticket.category.repositories.CategoryRepository;
import com.koda.kodaticket.movie.dtos.MovieRequest;
import com.koda.kodaticket.movie.models.Movie;
import com.koda.kodaticket.movie.repositories.MovieRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovieService {
    private final MovieRepository movieRepository;
    private final CategoryRepository categoryRepository;

    public List<Movie> findAll() {
        return movieRepository.findAll();
    }

    public Optional<Movie> findById(long id) {
        return movieRepository.findById(id);
    }

    @Transactional
    public Movie create(MovieRequest request) {
        Set<Category> categories = resolveCategories(request.categoryIds());

        Movie movie = new Movie(request.title(), request.durationMinutes(), request.releaseDate(), request.rating(),
                categories);

        return movieRepository.save(movie);
    }

    @Transactional
    public Optional<Movie> update(long id, MovieRequest request) {
        return movieRepository.findById(id)
                .map(movie -> {
                    Set<Category> categories = resolveCategories(request.categoryIds());
                    movie.updateDetails(
                            request.title().trim(),
                            request.durationMinutes(),
                            request.releaseDate(),
                            request.rating().trim(),
                            categories);
                    return movie;
                });

    }

    @Transactional
    public boolean delete(long id) {
        if (!movieRepository.existsById(id)) {
            return false;
        }
        movieRepository.deleteById(id);
        return true;
    }

    private Set<Category> resolveCategories(Set<Long> categoryIds) {
        List<Category> found = categoryRepository.findAllById(categoryIds);

        if (found.size() != categoryIds.size()) {
            throw new IllegalArgumentException("One or more category IDs were not found.");
        }

        return new HashSet<>(found);
    }

}
