package com.koda.kodaticket.showtime.dtos;

import java.math.BigDecimal;
import java.time.Instant;

import com.koda.kodaticket.showtime.enums.ShowtimeStatus;

public record ShowtimeSummaryProjection(
        Long id,
        Long movieId,
        String movieTitle,
        Long studioId,
        String studioName,
        String cinemaName,
        Instant startTime,
        Instant endTime,
        BigDecimal price,
        ShowtimeStatus status) {

}
