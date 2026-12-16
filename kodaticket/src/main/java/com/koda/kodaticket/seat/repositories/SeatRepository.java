package com.koda.kodaticket.seat.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaticket.seat.models.Seat;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByStudioIdOrderBySeatNumberAsc(Long studioId);

    List<Seat> findByStudioIdAndAvailableOrderBySeatNumberAsc(Long studioId, boolean available);

    List<Seat> findByStudioIdAndSeatTypeIgnoreCaseOrderBySeatNumberAsc(Long studioId, String seatType);

    List<Seat> findByStudioIdAndSeatTypeIgnoreCaseAndAvailableOrderBySeatNumberAsc(
            Long studioId, String seatType, boolean available);

    boolean existsByStudioIdAndSeatNumberIgnoreCase(Long studioId, String seatNumber);
}
