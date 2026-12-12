package com.koda.kodaticket.ticket.models;

import java.math.BigDecimal;

import com.koda.kodaticket.category.models.Category;
import com.koda.kodaticket.ticket.enums.TicketPriority;
import com.koda.kodaticket.ticket.enums.TicketStatus;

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
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "tickets")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "name is required")
    @Size(max = 120)
    @Column(name = "eventName", nullable = false, precision = 14, scale = 2)
    private String eventName;

    @NotNull(message = "ticket price required")
    @DecimalMin(value = "0.0", inclusive = false, message = "price cannot less than zero")
    @Digits(integer = 12, fraction = 2)
    @Column(name = "price", nullable = false, precision = 14, scale = 2)
    private BigDecimal price;

    @PositiveOrZero
    @Max(1_000_000)
    @Column(name = "availableStock", nullable = false)
    private int availableStock;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private TicketStatus status = TicketStatus.AVAILABLE;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 30)
    private TicketPriority priority;

    @NotNull(message = "category is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public Ticket(String eventName, BigDecimal price, int availableStock, TicketStatus status,
            TicketPriority priority, Category category) {
        updateDetails(eventName, price, availableStock, status, priority, category);
    }

    public void updateDetails(String eventName, BigDecimal price, int availableStock, TicketStatus status,
            TicketPriority priority, Category category) {
        this.eventName = eventName;
        this.price = price;
        this.availableStock = availableStock;
        this.status = status;
        this.priority = priority;
        this.category = category;
    }
}
