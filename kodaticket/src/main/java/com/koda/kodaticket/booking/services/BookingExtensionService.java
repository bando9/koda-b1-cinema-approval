package com.koda.kodaticket.booking.services;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaticket.booking.dtos.ExtensionRequest;
import com.koda.kodaticket.booking.dtos.ExtensionResponse;
import com.koda.kodaticket.booking.dtos.RejectExtensionRequest;
import com.koda.kodaticket.booking.events.BookingExtensionDecided;
import com.koda.kodaticket.booking.exception.BookingNotFoundException;
import com.koda.kodaticket.booking.exception.ExtensionConflictException;
import com.koda.kodaticket.booking.models.Booking;
import com.koda.kodaticket.booking.models.BookingExtension;
import com.koda.kodaticket.booking.repositories.BookingExtensionRepository;
import com.koda.kodaticket.booking.repositories.BookingRepository;
import com.koda.kodaticket.booking.security.CurrentAccount;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingExtensionService {
        private static final Duration EXTENSION_TIME = Duration.ofMinutes(5);

        private final BookingRepository bookingRepository;
        private final BookingExtensionRepository extensionRepository;
        private final CurrentAccount currentAccount;
        private final ApplicationEventPublisher publisher;

        // Method Helper
        // lockBooking()
        private Booking lockBooking(long reservationid) {
                return bookingRepository.lockById(reservationid)
                                .orElseThrow(BookingNotFoundException::new);
        }

        // requireActive()
        private void requireActive(Booking booking, Instant now) {
                if (!booking.isActiveAt(now)) {
                        throw new ExtensionConflictException(
                                        "Reservasi sudah tidak aktif atau kedaluwarsa");
                }
        }

        // requirePending()
        private BookingExtension requirePending(long reservationId) {
                var extension = extensionRepository
                                .findByBookingId(reservationId)
                                .orElseThrow(BookingNotFoundException::new);
                if (!extension.isPending()) {
                        throw new ExtensionConflictException(
                                        "Pengajuan sudah memiliki status akhir");
                }
                return extension;
        }

        // requireDifferentActor()
        private void requireDifferentActor(BookingExtension extension, long adminId) {
                if (extension.getRequestedBy() == adminId) {
                        throw new org.springframework.security.access.AccessDeniedException(
                                        "Tidak dapat memutuskan pengajuan sendiri");
                }
        }

        // submit()
        @PreAuthorize("hasRole('CUSTOMER')")
        @Transactional(isolation = Isolation.READ_COMMITTED)
        public ExtensionResponse submit(long reservationId, ExtensionRequest request) {
                long customerId = currentAccount.requireAny("CUSTOMER");
                var booking = lockBooking(reservationId);
                if (booking.getUser().getId() != customerId) {
                        throw new BookingNotFoundException();
                }
                Instant now = Instant.now()
                                .truncatedTo(ChronoUnit.MILLIS);
                requireActive(booking, now);

                if (extensionRepository.findByBookingId(reservationId).isPresent()) {
                        throw new ExtensionConflictException(
                                        "Reservasi ini sudah memiliki pengajuan");
                }
                var extension = new BookingExtension(
                                reservationId,
                                customerId,
                                request.reason().strip(), now, booking.getExpiresAt());
                var saved = extensionRepository.saveAndFlush(extension);
                return ExtensionResponse.from(saved, booking);
        }

        // reject()
        @PreAuthorize("hasAnyRole('STORE_ADMIN', 'SUPER_ADMIN')")
        @Transactional(isolation = Isolation.READ_COMMITTED)
        public ExtensionResponse reject(long reservationId, RejectExtensionRequest request) {
                long adminId = currentAccount.requireAny(
                                "STORE_ADMIN", "SUPER_ADMIN");
                var reservation = lockBooking(reservationId);
                var extension = requirePending(reservationId);
                requireDifferentActor(extension, adminId);

                Instant now = Instant.now()
                                .truncatedTo(ChronoUnit.MILLIS);
                requireActive(reservation, now);
                extension.reject(adminId, now, request.reason().strip());
                publishDecision(extension);
                return ExtensionResponse.from(extension, reservation);
        }

        private void publishDecision(BookingExtension extension) {
                String eventId = "EVT-" + UUID.randomUUID()
                                .toString()
                                .replace("-", "")
                                .toUpperCase(Locale.ROOT);

                var event = new BookingExtensionDecided(
                                eventId,
                                extension.getId(),
                                extension.getBookingId(),
                                extension.getRequestedBy(),
                                extension.getStatus());
                publisher.publishEvent(event);
        }

        @PreAuthorize("hasRole('CUSTOMER')")
        @Transactional(readOnly = true)
        public ExtensionResponse findMine(long reservationId) {
                long customerId = currentAccount.requireAny("CUSTOMER");
                var reservation = bookingRepository.findByIdAndUserId(reservationId, customerId)
                                .orElseThrow(BookingNotFoundException::new);
                var extension = extensionRepository.findByBookingId(reservationId)
                                .orElseThrow(BookingNotFoundException::new);
                return ExtensionResponse.from(extension, reservation);
        }

        @PreAuthorize("hasAnyRole('STORE_ADMIN', 'SUPER_ADMIN')")
        @Transactional(isolation = Isolation.READ_COMMITTED)
        public ExtensionResponse approve(long reservationId) {
                long adminId = currentAccount.requireAny(
                                "STORE_ADMIN",
                                "SUPER_ADMIN");
                var reservation = lockBooking(reservationId);
                var extension = requirePending(reservationId);
                requireDifferentActor(extension, adminId);
                Instant now = Instant.now()
                                .truncatedTo(ChronoUnit.MILLIS);
                requireActive(reservation, now);
                reservation.extend(EXTENSION_TIME, now);
                extension.approve(
                                adminId,
                                now,
                                reservation.getExpiresAt());
                publishDecision(extension);
                return ExtensionResponse.from(extension, reservation);
        }
}
