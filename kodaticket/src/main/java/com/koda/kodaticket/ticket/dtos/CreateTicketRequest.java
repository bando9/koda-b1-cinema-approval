package com.koda.kodaticket.ticket.dtos;

import java.math.BigDecimal;

import com.koda.kodaticket.ticket.enums.TicketPriority;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
                @NotBlank(message = "event name is required") @Size(max = 120, message = "ticket name maksimal 120 character") String eventName,
                @NotNull(message = "price is required") @DecimalMin(value = "0.01", message = "ticket price must be greated than zero") @Digits(integer = 12, fraction = 12, message = "Invalid ticket price precision") BigDecimal price,
                @NotNull(message = "ticket stock is required") @PositiveOrZero(message = "ticket stock cannot bet negative") @Max(value = 500, message = "Ticket stock over") Integer availableStock,
                @NotNull(message = "priority is required") TicketPriority priority,
                @NotNull(message = "Category ID is required") @Positive(message = "Category ID must be positive") Long categoryId) {

}
