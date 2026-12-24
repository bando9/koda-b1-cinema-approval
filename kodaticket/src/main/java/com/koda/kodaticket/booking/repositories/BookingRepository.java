package com.koda.kodaticket.booking.repositories;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaticket.booking.enums.BookingStatus;
import com.koda.kodaticket.booking.models.Booking;

import jakarta.persistence.LockModeType;

public interface BookingRepository extends JpaRepository<Booking, Long> {
        Optional<Booking> findByIdAndUserId(long id, long userId);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("select b from Booking b where b.id = :id")
        Optional<Booking> lockById(@Param("id") Long id);

        @EntityGraph(attributePaths = { "showtime", "showtime.movie", "showtime.studio" })
        Page<Booking> findByUserId(Long userId, Pageable pageable);

        @EntityGraph(attributePaths = {
                        "appuser",
                        "showtime",
                        "showtime.movie",
                        "showtime.studio",
                        "showtime.studio.cinema",
                        "items",
                        "items.showtimeSeat",
                        "items.showtimeSeat.seat",

        })
        Optional<Booking> findWithDetailsById(Long id);

        @EntityGraph(attributePaths = { "items", "item.showtimeSeat" })
        @Query("""
                            SELECT b FROM Booking b
                            WHERE b.status = :status
                                AND b.expiresAt <= :now
                        """)
        List<Booking> findExpiredBookings(
                        @Param("status") BookingStatus status,
                        @Param("now") Instant now);

        @EntityGraph(attributePaths = { "showtime", "items", "items.showtimeSeat", "items.showtimeSeat.seat" })
        Optional<Booking> findByIdAndUserId(Long id, Long userId);

        @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
        @Query("""
                            SELECT b.id FROM Booking b
                            where b.status = :status
                                AND b.expiresAt <= :now
                            ORDER BY b.expiresAt ASC, b.id ASC
                        """)
        List<Long> findDueIds(@Param("status") BookingStatus status, @Param("now") Instant now, Pageable pageable);
}
