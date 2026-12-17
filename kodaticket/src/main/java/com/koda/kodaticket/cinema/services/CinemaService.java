package com.koda.kodaticket.cinema.services;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.koda.kodaticket.cinema.dtos.CinemaRequest;
import com.koda.kodaticket.cinema.dtos.CinemaResponse;
import com.koda.kodaticket.cinema.models.Cinema;
import com.koda.kodaticket.cinema.repositories.CinemaRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CinemaService {
    private final CinemaRepository repository;

    public Page<CinemaResponse> findAll(String city, Pageable pageable) {
        Page<Cinema> page = (city != null && !city.isBlank())
                ? repository.findByCityIgnoreCase(city.trim(), pageable)
                : repository.findAll(pageable);

        return page.map(CinemaResponse::from);
    }

    public Optional<CinemaResponse> findById(long id) {
        return repository.findById(id)
                .map(CinemaResponse::from);
    }

    @Transactional
    public CinemaResponse create(CinemaRequest request) {
        String name = request.name().trim();
        String city = request.city().trim();

        if (repository.existsByNameIgnoreCaseAndCityIgnoreCase(name, city)) {
            throw new IllegalArgumentException("Cinema '" + name + "' already exists");
        }

        Cinema saved = repository.save(new Cinema(name, city, request.address().trim()));

        return CinemaResponse.from(saved);
    }

    @Transactional
    public Optional<CinemaResponse> update(long id, CinemaRequest request) {
        return repository.findById(id)
                .map(cinema -> {
                    cinema.updateDetails(
                            request.name().trim(),
                            request.city().trim(),
                            request.address().trim());
                    return CinemaResponse.from(cinema);
                });
    }

    @Transactional
    public boolean delete(long id) {
        if (!repository.existsById(id)) {
            return false;
        }

        repository.deleteById(id);
        return true;
    }
}
