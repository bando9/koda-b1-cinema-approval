package com.koda.kodaticket.studio.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.koda.kodaticket.cinema.models.Cinema;
import com.koda.kodaticket.cinema.repositories.CinemaRepository;
import com.koda.kodaticket.studio.dtos.StudioRequest;
import com.koda.kodaticket.studio.dtos.StudioResponse;
import com.koda.kodaticket.studio.exception.ResourceNotFoundException;
import com.koda.kodaticket.studio.models.Studio;
import com.koda.kodaticket.studio.repositories.StudioRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudioService {
    private final StudioRepository studioRepository;
    private final CinemaRepository cinemaRepository;

    public Page<StudioResponse> findAll(Long cinemaId, String studioType, Pageable pageable) {
        Page<Studio> page;
        if (cinemaId != null) {
            page = studioRepository.findByCinemaId(cinemaId, pageable);
        } else if (studioType != null && !studioType.isBlank()) {
            page = studioRepository.findByStudioTypeIgnoreCase(studioType.trim(), pageable);
        } else {
            page = studioRepository.findAll(pageable);
        }

        return page.map((StudioResponse::from));
    }

    public List<StudioResponse> findByCinemaAndType(long cinemaId, String studioType) {
        return studioRepository.findByCinemaIdAndStudioTypeIgnoreCase(cinemaId, studioType.trim())
                .stream()
                .map(StudioResponse::from).toList();
    }

    public Optional<StudioResponse> findById(long id) {
        return studioRepository.findWithCinemaById(id)
                .map(StudioResponse::from);
    }

    @Transactional
    public StudioResponse create(StudioRequest req) {
        Cinema cinema = cinemaRepository.findById(req.cinemaId())
                .orElseThrow(() -> new ResourceNotFoundException("Cinema not found with id: " + req.cinemaId()));

        String normalizedName = req.name().trim();
        if (studioRepository.existsByCinemaIdAndNameIgnoreCase(cinema.getId(), normalizedName)) {
            throw new IllegalArgumentException("Studio '" + normalizedName + "' already exists in this cinema");
        }

        Studio studio = new Studio(cinema, normalizedName, req.studioType().trim().toUpperCase(), req.capacity());
        cinema.addStudio(studio);
        Studio saved = studioRepository.save(studio);

        return StudioResponse.from(saved);
    }

    @Transactional
    public Optional<StudioResponse> update(long id, StudioRequest req) {
        return studioRepository.findWithCinemaById(id)
                .map(studio -> {
                    studio.updateDetails(
                            req.name().trim(),
                            req.studioType().trim().toUpperCase(),
                            req.capacity());

                    return StudioResponse.from(studio);
                });
    }

    @Transactional
    public boolean delete(long id) {
        if (!studioRepository.existsById(id)) {
            return false;
        }
        studioRepository.deleteById(id);
        return true;
    }
}
