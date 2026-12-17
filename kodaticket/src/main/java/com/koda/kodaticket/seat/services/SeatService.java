package com.koda.kodaticket.seat.services;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.koda.kodaticket.seat.dtos.BulkSeatRequest;
import com.koda.kodaticket.seat.dtos.SeatRequest;
import com.koda.kodaticket.seat.dtos.SeatResponse;
import com.koda.kodaticket.seat.models.Seat;
import com.koda.kodaticket.seat.repositories.SeatRepository;
import com.koda.kodaticket.studio.exception.ResourceNotFoundException;
import com.koda.kodaticket.studio.models.Studio;
import com.koda.kodaticket.studio.repositories.StudioRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final StudioRepository studioRepository;

    public List<SeatResponse> findByStudioId(long studioId, String seatType, Boolean available) {
        if (!studioRepository.existsById(studioId)) {
            throw new ResourceNotFoundException("Studio not found with id: " + studioId);
        }

        List<Seat> seats;
        boolean hasType = seatType != null && !seatType.isBlank();

        if (hasType && available != null) {
            seats = seatRepository.findByStudioIdAndSeatTypeIgnoreCaseAndAvailableOrderBySeatNumberAsc(
                    studioId, seatType.trim(), available);
        } else if (hasType) {
            seats = seatRepository.findByStudioIdAndSeatTypeIgnoreCaseOrderBySeatNumberAsc(
                    studioId, seatType.trim());
        } else if (available != null) {
            seats = seatRepository.findByStudioIdAndAvailableOrderBySeatNumberAsc(studioId, available);
        } else {
            seats = seatRepository.findByStudioIdOrderBySeatNumberAsc(studioId);
        }

        return seats.stream().map(SeatResponse::from).toList();
    }

    @Transactional
    public SeatResponse createSeat(long studioId, SeatRequest req) {
        Studio studio = studioRepository.findById(studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Studio not found with id: " + studioId));

        String normalizedSeatNumber = req.seatNumber().trim().toUpperCase();

        if (seatRepository.existsByStudioIdAndSeatNumberIgnoreCase(studioId, normalizedSeatNumber)) {
            throw new IllegalArgumentException(
                    "Seat number '" + normalizedSeatNumber + "' already exists in studio id: " + studioId);
        }

        boolean isAvailable = req.available() != null ? req.available() : true;
        Seat seat = new Seat(studio, normalizedSeatNumber, req.seatType().trim().toUpperCase(), isAvailable);
        studio.addSeat(seat);

        Seat saved = seatRepository.save(seat);
        return SeatResponse.from(saved);
    }

    @Transactional
    public List<SeatResponse> createBulkSeats(long studioId, BulkSeatRequest req) {
        Studio studio = studioRepository.findById(studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Studio not found with id: " + studioId));

        Set<String> seenInRequest = new HashSet<>();
        List<Seat> seatsToSave = new ArrayList<>();

        for (SeatRequest item : req.seats()) {
            String normalizedSeatNumber = item.seatNumber().trim().toUpperCase();

            if (!seenInRequest.add(normalizedSeatNumber)) {
                throw new IllegalArgumentException("Duplicate seat number in request: " + normalizedSeatNumber);
            }

            if (seatRepository.existsByStudioIdAndSeatNumberIgnoreCase(studioId, normalizedSeatNumber)) {
                throw new IllegalArgumentException(
                        "Seat number '" + normalizedSeatNumber + "' already exists in studio id: " + studioId);
            }

            boolean isAvailable = item.available() != null ? item.available() : true;
            Seat seat = new Seat(studio, normalizedSeatNumber, item.seatType().trim().toUpperCase(), isAvailable);
            studio.addSeat(seat);
            seatsToSave.add(seat);
        }

        return seatRepository.saveAll(seatsToSave).stream()
                .map(SeatResponse::from)
                .toList();
    }
}
