package com.koda.kodaticket.showtime.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodaticket.showtime.dtos.ShowtimeSeatProjection;
import com.koda.kodaticket.showtime.enums.ShowtimeSeatStatus;
import com.koda.kodaticket.showtime.models.ShowtimeSeat;

import jakarta.persistence.LockModeType;

public interface ShowtimeSeatRepository extends JpaRepository<ShowtimeSeat, Long> {

  @Query("""
      SELECT new com.koda.kodaticket.showtime.dtos.ShowtimeSeatProjection(
          ss.id, ss.showtime.id, seat.id, seat.seatNumber, seat.seatType, ss.status
      )
      FROM ShowtimeSeat ss
      JOIN ss.seat seat
      WHERE ss.showtime.id = :showtimeId
        AND (:status IS NULL OR ss.status = :status)
      ORDER BY seat.seatNumber ASC
      """)
  List<ShowtimeSeatProjection> findSeatsByShowtimeId(
      @Param("showtimeId") Long showtimeId,
      @Param("status") ShowtimeSeatStatus status);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(value = """
        SELECT ss FROM ShowtimeSeat ss
        JOIN FETCH ss.seat
        WHERE ss.showtime.id = :showtimeId
          AND ss.id IN :showtimeSeatIds
        ORDER BY ss.id ASC
      """)
  List<ShowtimeSeat> findAllForUpdate(
      @Param("showtimeId") Long showtimeId,
      @Param("showtimeSeatIds") List<Long> showtimeSeatIds);
}