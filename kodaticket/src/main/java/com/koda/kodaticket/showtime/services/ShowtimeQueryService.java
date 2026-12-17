package com.koda.kodaticket.showtime.services;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaticket.common.dtos.PageResponse;
import com.koda.kodaticket.showtime.dtos.ShowtimeSeatProjection;
import com.koda.kodaticket.showtime.dtos.ShowtimeSummaryProjection;
import com.koda.kodaticket.showtime.enums.ShowtimeSeatStatus;
import com.koda.kodaticket.showtime.enums.ShowtimeStatus;
import com.koda.kodaticket.showtime.repositories.ShowtimeRepository;
import com.koda.kodaticket.showtime.repositories.ShowtimeSeatRepository;
import com.koda.kodaticket.studio.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShowtimeQueryService {
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "startTime", "endTime", "price");

    private final ShowtimeRepository showtimeRepository;
    private final ShowtimeSeatRepository showtimeSeatRepository;

    @Transactional(readOnly = true)
    public PageResponse<ShowtimeSummaryProjection> findByMovie(long movieId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "startTime"));
        Page<ShowtimeSummaryProjection> result = showtimeRepository.findByMovieId(movieId, pageable);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public PageResponse<ShowtimeSummaryProjection> search(
            String keyword,
            long movieId,
            long studioId,
            ShowtimeStatus status,
            int page,
            int size,
            String sortBy,
            Sort.Direction direction) {
        String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, safeSortBy));

        Page<ShowtimeSummaryProjection> result = showtimeRepository.searchShowtimes(
                keyword != null ? keyword.trim() : "",
                movieId,
                studioId,
                status,
                pageable);

        return PageResponse.from(result);
    }

    public List<ShowtimeSeatProjection> findSeats(long showtimeId, ShowtimeSeatStatus status) {
        if (!showtimeRepository.existsById(showtimeId)) {
            throw new ResourceNotFoundException("Showtime not found with id: " + showtimeId);
        }
        return showtimeSeatRepository.findSeatsByShowtimeId(showtimeId, status);
    }
}
