package com.koda.kodaticket.notification.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaticket.notification.enums.NotificationState;
import com.koda.kodaticket.notification.models.BookingNotification;

public interface BookingNotificationRepository extends JpaRepository<BookingNotification, Long> {
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Modifying
    @Query("""
            update BookingNotification n set n.status = :target
            where n.eventId = :eventId
            and n.status = :expected
            """)
    int changeStatus(
            @Param("eventId") String eventId,
            @Param("expected") NotificationState expected,
            @Param("target") NotificationState target);
}
