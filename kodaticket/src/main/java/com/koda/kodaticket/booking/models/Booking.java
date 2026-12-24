package com.koda.kodaticket.booking.models;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.koda.kodaticket.auth.models.AppUser;
import com.koda.kodaticket.booking.enums.BookingStatus;
import com.koda.kodaticket.showtime.models.Showtime;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "bookings", uniqueConstraints = @UniqueConstraint(name = "uk_bookings_code", columnNames = "booking_code"))
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "showtime_id", nullable = false)
    private Showtime showtime;

    @Column(name = "booking_code", nullable = false, length = 30)
    private String bookingCode;

    @Column(name = "total_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private BookingStatus status;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BookingItem> items = new ArrayList<>();

    public Booking(AppUser user, Showtime showtime, String bookingCode, BigDecimal totalAmount, Instant expiresAt) {
        this.user = user;
        this.showtime = showtime;
        this.bookingCode = bookingCode;
        this.totalAmount = totalAmount;
        this.status = BookingStatus.HELD;
        this.expiresAt = expiresAt;
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void addItem(BookingItem item) {
        this.items.add(item);
        item.assignBooking(this);
    }

    public void updateStatus(BookingStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public boolean isExpired(Instant now) {
        return this.status == BookingStatus.HELD && !this.expiresAt.isAfter(now);
    }

    public boolean expireIfDue(Instant now) {
        if (status != BookingStatus.HELD || expiresAt.isAfter(now)) {
            return false;
        }
        status = BookingStatus.EXPIRED;
        return true;
    }

    public boolean isActiveAt(Instant now) {
        return status == BookingStatus.HELD
                && expiresAt.isAfter(now);
    }

    public void extend(Duration duration, Instant now) {
        if (!isActiveAt(now)) {
            throw new IllegalStateException("The booking is no longer active.");
        }

        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException(
                    "The additional duration must be positive");
        }
        expiresAt = expiresAt.plus(duration);
    }

}
