
package com.smartdesk.ticket;

import com.smartdesk.ticket.dto.*;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // Create a ticket
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ENGINEER', 'ADMIN')")
    public TicketResponse create(
            @Valid @RequestBody CreateTicketRequest request) {

        return ticketService.create(request);
    }

    // Get tickets - temporarily restricted to admin
    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ENGINEER', 'ADMIN')")
    public List<TicketResponse> findAll() {

        return ticketService.findAll();
    }

    // Get ticket by ID - temporarily restricted to admin
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ENGINEER', 'ADMIN')")
    public TicketResponse findById(@PathVariable Long id) {

        return ticketService.findById(id);
    }

    // Update ticket status
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ENGINEER', 'ADMIN')")
    public TicketResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketStatusRequest request) {

        return ticketService.updateStatus(id, request);
    }

    // Update ticket details
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ENGINEER', 'ADMIN')")
    public TicketResponse updateTicket(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketRequest request) {

        return ticketService.updateTicket(id, request);
    }

    // Assign a ticket
    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public TicketResponse assignTicket(
            @PathVariable Long id,
            @Valid @RequestBody AssignTicketRequest request) {

        return ticketService.assignTicket(id, request);
    }

    // Search and filter tickets
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ENGINEER', 'ADMIN')")
    public Page<TicketResponse> searchTickets(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be >= 0 and size must be between 1 and 100"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.DESC, "id"))
        );

        return ticketService.searchTickets(
                status,
                priority,
                keyword,
                pageable
        );
    }
}
