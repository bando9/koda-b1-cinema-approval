package com.koda.kodaticket.showtime.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaticket.showtime.enums.ShowtimeSeatStatus;
import com.koda.kodaticket.showtime.models.ShowtimeSeat;
import com.koda.kodaticket.showtime.repositories.ShowtimeSeatRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShowtimeSeatService {
    private final ShowtimeSeatRepository repository;

    @Transactional(propagation = Propagation.MANDATORY)
    public List<ShowtimeSeat> holdSeats(
            Long showtimeId, List<Long> showtimeSeatIds) {
        List<Long> uniqueIds = showtimeSeatIds.stream().distinct().toList();

        List<ShowtimeSeat> lockedSeats = repository.findAllForUpdate(showtimeId, uniqueIds);

        if (lockedSeats.size() != uniqueIds.size()) {
            throw new IllegalArgumentException("One or more selected seat don't belong in this showtime");
        }

        for (ShowtimeSeat seat : lockedSeats) {
            if (seat.getStatus() != ShowtimeSeatStatus.AVAILABLE) {
                throw new IllegalArgumentException(
                        "Seat " + seat.getSeat().getSeatNumber() + " is no longer available");
            }

            seat.updateStatus(ShowtimeSeatStatus.HELD);
        }

        return lockedSeats;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void releaseSeats(Long showtimeId, List<Long> showtimeSeatIds) {
        if (showtimeSeatIds.isEmpty()) {
            return;
        }

        List<ShowtimeSeat> lockedSeats = repository.findAllForUpdate(showtimeId, showtimeSeatIds);
        for (ShowtimeSeat seat : lockedSeats) {
            if (seat.getStatus() == ShowtimeSeatStatus.HELD) {
                seat.updateStatus(ShowtimeSeatStatus.AVAILABLE);
            }
        }
    }
}
