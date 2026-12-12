package com.koda.kodaticket.ticket.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaticket.category.models.Category;
import com.koda.kodaticket.category.repositories.CategoryRepository;
import com.koda.kodaticket.common.aspect.TrackExecutionTime;
import com.koda.kodaticket.ticket.config.TicketProperties;
import com.koda.kodaticket.ticket.enums.TicketPriority;
import com.koda.kodaticket.ticket.enums.TicketStatus;
import com.koda.kodaticket.ticket.exceptions.InvalidTicketRequestException;
import com.koda.kodaticket.ticket.exceptions.TicketRuleViolationException;
import com.koda.kodaticket.ticket.models.Ticket;
import com.koda.kodaticket.ticket.models.TicketPage;
import com.koda.kodaticket.ticket.repositories.TicketRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
    // private static final int MAX_PAGE_SIZE = 100;
    // private static final BigDecimal MIN_TICKET_PRICE = new BigDecimal("1000");
    private final TicketProperties properties;
    private final TicketRepository repository;
    private final CategoryRepository categoryRepository;

    public Optional<Ticket> findByIdViaSelfInvocation(long id) {
        return this.findById(id);
    }

    @TrackExecutionTime
    @Transactional
    public TicketPage findPage(Long afterId, int size) {
        if (afterId < 0) {
            throw new InvalidTicketRequestException("Cannot be negative");
        }

        if (size < 1 || size > properties.maxPageSize()) {
            throw new InvalidTicketRequestException("Page size must be between 1 and 100");
        }

        var pageable = PageRequest.of(0, size + 1);

        List<Ticket> results = repository.findByIdGreaterThanOrderByIdAsc(afterId, pageable);

        boolean hasMore = results.size() > size;

        List<Ticket> items = hasMore ? results.subList(0, size) : results;

        Long nextCursor = hasMore ? items.getLast().getId() : null;

        return new TicketPage(items, nextCursor);

    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public Optional<Ticket> findById(long id) {
        validateId(id);
        return repository.findById(id);
    }

    // CREATE
    @Transactional
    @TrackExecutionTime
    public Ticket create(String eventName, BigDecimal price, int availableStock, TicketPriority priority,
            long categoryId) {

        validatePrice(price);

        // 3. Ambil entity Category dari database berdasarkan categoryId
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + categoryId));

        // 4. Masukkan objek category ke constructor Ticket yang baru
        Ticket ticket = new Ticket(
                normalizedName(eventName),
                price,
                availableStock,
                TicketStatus.AVAILABLE,
                priority,
                category);

        return repository.save(ticket);
    }

    // UPDATE
    @TrackExecutionTime
    @Transactional
    public Optional<Ticket> update(
            long id, String name, BigDecimal price, int availableStock, TicketStatus status, TicketPriority priority) {
        validateId(id);
        validatePrice(price);

        return repository.findById(id)
                .map(ticket -> {
                    ticket.updateDetails(
                            normalizedName(name),
                            price,
                            availableStock,
                            status,
                            priority,
                            ticket.getCategory());
                    return repository.save(ticket);
                });
    }

    @TrackExecutionTime
    @Transactional
    public boolean deletedById(long id) {
        validateId(id);

        return repository.findById(id).map(ticket -> {
            repository.delete(ticket);
            return true;
        }).orElse(false);
        // return repository.deleteById(id);
    }

    // *Helper
    public void validateId(long id) {
        if (id <= 0) {
            throw new InvalidTicketRequestException("Ticket ID <= 0");
        }
    }

    public void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(properties.minPrice()) < 0) {
            throw new TicketRuleViolationException("Minimum ticket price is IDR 1000.");
        }
    }

    public String normalizedName(String name) {
        return name == null ? null : name.strip();
    }
}
