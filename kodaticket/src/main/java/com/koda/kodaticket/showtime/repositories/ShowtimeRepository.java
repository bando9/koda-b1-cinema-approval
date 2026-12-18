package com.koda.kodaticket.showtime.repositories;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodaticket.showtime.dtos.ShowtimeSummaryProjection;
import com.koda.kodaticket.showtime.enums.ShowtimeStatus;
import com.koda.kodaticket.showtime.models.Showtime;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
        @Query("""
                        SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
                        FROM Showtime s
                        WHERE s.studio.id = :studioId
                            AND s.status <> com.koda.kodaticket.showtime.enums.ShowtimeStatus.CANCELLED
                            AND s.startTime < :endTime
                            AND s.endTime > :startTime
                        """)
        boolean existsOverlappingShowtime(
                        @Param("studioId") Long studioId,
                        @Param("startTime") Instant startTime,
                        @Param("endTime") Instant endTime);

        @Query("""
                        SELECT new com.koda.kodaticket.showtime.dtos.ShowtimeSummaryProjection(
                            s.id, m.id, m.title, st.id, st.name, c.name,
                            s.startTime, s.endTime, s.price, s.status
                        )
                        FROM Showtime s
                        JOIN s.movie m
                        JOIN s.studio st
                        JOIN st.cinema c
                        WHERE m.id = :movieId
                        """)
        Page<ShowtimeSummaryProjection> findByMovieId(
                        @Param("movieId") Long movieId,
                        Pageable pageable);

        @Query("""
                        SELECT new com.koda.kodaticket.showtime.dtos.ShowtimeSummaryProjection(
                            s.id, m.id, m.title, st.id, st.name, c.name,
                            s.startTime, s.endTime, s.price, s.status
                        )
                        FROM Showtime s
                        JOIN s.movie m
                        JOIN s.studio st
                        JOIN st.cinema c
                        WHERE (:keyword = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
                          AND (:movieId = 0 OR m.id = :movieId)
                          AND (:studioId = 0 OR st.id = :studioId)
                          AND (:status IS NULL OR s.status = :status)
                        """)
        Page<ShowtimeSummaryProjection> searchShowtimes(
                        @Param("keyword") String keyword,
                        @Param("movieId") long movieId,
                        @Param("studioId") long studioId,
                        @Param("status") ShowtimeStatus status,
                        Pageable pageable);

        @EntityGraph(attributePaths = { "movie", "studio", "studio.cinema" })
        Optional<Showtime> findWithDetailsById(Long id);
}
