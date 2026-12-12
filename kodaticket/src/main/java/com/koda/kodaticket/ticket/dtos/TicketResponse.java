package com.koda.kodaticket.ticket.dtos;

import java.math.BigDecimal;

import com.koda.kodaticket.ticket.enums.TicketPriority;
import com.koda.kodaticket.ticket.enums.TicketStatus;
import com.koda.kodaticket.ticket.models.Ticket;

public record TicketResponse(
        long id,
        String eventName,
        BigDecimal price,
        int availableStock,
        TicketStatus status,
        TicketPriority priority,
        long categoryId) {

    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getEventName(),
                ticket.getPrice(),
                ticket.getAvailableStock(),
                ticket.getStatus(),
                ticket.getPriority(),
                ticket.getCategory().getId());
    }
}
