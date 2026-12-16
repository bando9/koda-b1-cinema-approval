package com.koda.kodaticket.studio.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaticket.studio.models.Studio;

public interface StudioRepository extends JpaRepository<Studio, Long> {

    Page<Studio> findByCinemaId(Long cinemaId, Pageable pageable);

    List<Studio> findByCinemaIdAndStudioTypeIgnoreCase(Long cinemaId, String studioType);

    Page<Studio> findByStudioTypeIgnoreCase(String studioType, Pageable pageable);

    @EntityGraph(attributePaths = "cinema")
    Optional<Studio> findWithCinemaById(Long id);

    boolean existsByCinemaIdAndNameIgnoreCase(Long cinemaId, String name);
}
