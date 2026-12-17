package com.koda.kodaticket.showtime.dtos;

import com.koda.kodaticket.showtime.enums.ShowtimeSeatStatus;

public record ShowtimeSeatProjection(
        Long id,
        Long showtimeId,
        Long seatId,
        String seatNumber,
        String seatType,
        ShowtimeSeatStatus status) {

}
