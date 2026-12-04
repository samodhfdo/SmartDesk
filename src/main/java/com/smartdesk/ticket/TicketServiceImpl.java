
package com.smartdesk.ticket;

import com.smartdesk.category.Category;
import com.smartdesk.category.CategoryRepository;
import com.smartdesk.common.ResourceNotFoundException;

import com.smartdesk.ticket.dto.CreateTicketRequest;
import com.smartdesk.ticket.dto.TicketResponse;
import com.smartdesk.ticket.dto.UpdateTicketRequest;
import com.smartdesk.ticket.dto.UpdateTicketStatusRequest;

import com.smartdesk.user.User;
import com.smartdesk.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartdesk.ticket.dto.AssignTicketRequest;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.smartdesk.security.CurrentUserService;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.smartdesk.user.UserRole;
import org.springframework.security.access.AccessDeniedException;

@Service
@Transactional
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final TicketAccessService ticketAccessService;

    // Constructor Dependency Injection

    public TicketServiceImpl(
            TicketRepository ticketRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            CurrentUserService currentUserService,
            TicketAccessService ticketAccessService) {

        this.ticketRepository = ticketRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.ticketAccessService = ticketAccessService;
    }

    // CREATE A NEW TICKET

    @Override
    public TicketResponse create(CreateTicketRequest request) {

        Category category = categoryRepository
                .findById(request.categoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found: " + request.categoryId()
                        ));

        User reporter = currentUserService.getCurrentUser();

        Ticket ticket = new Ticket(
                request.title().trim(),
                request.description().trim(),
                request.priority(),
                category,
                reporter
        );

        Ticket savedTicket = ticketRepository.save(ticket);

        return TicketResponse.from(savedTicket);
    }


    // GET ALL TICKETS
    @Override
    @Transactional(readOnly = true)
    public List<TicketResponse> findAll() {

        User currentUser = currentUserService.getCurrentUser();

        Specification<Ticket> specification =
                TicketSpecification.visibleTo(currentUser);

        return ticketRepository.findAll(specification)
                .stream()
                .map(TicketResponse::from)
                .toList();
    }

    // GET A TICKET BY ID
    @Override
    @Transactional(readOnly = true)
    public TicketResponse findById(Long id) {

        User currentUser = currentUserService.getCurrentUser();

        Ticket ticket = getTicketOrThrow(id);

        ticketAccessService.validateViewAccess(
                ticket,
                currentUser
        );

        return TicketResponse.from(ticket);
    }


    // UPDATE TICKET STATUS
    @Override
    public TicketResponse updateStatus(
            Long id, UpdateTicketStatusRequest request) {

        User currentUser = currentUserService.getCurrentUser();

        Ticket ticket = getTicketOrThrow(id);

        ticketAccessService.validateStatusUpdateAccess(
                ticket,
                currentUser
        );

        ticket.updateStatus(request.status());

        Ticket updatedTicket = ticketRepository.save(ticket);

        return TicketResponse.from(updatedTicket);
    }


    // UPDATE TICKET DETAILS
    @Override
    public TicketResponse updateTicket(
            Long id, UpdateTicketRequest request) {

        User currentUser = currentUserService.getCurrentUser();

        Ticket ticket = getTicketOrThrow(id);

        ticketAccessService.validateEditAccess(
                ticket,
                currentUser
        );

        ticket.updateDetails(
                request.title().trim(),
                request.description().trim(),
                request.priority()
        );

        Ticket updatedTicket = ticketRepository.save(ticket);

        return TicketResponse.from(updatedTicket);
    }


    @Override
    public TicketResponse assignTicket(
            Long id, AssignTicketRequest request) {

        User currentUser = currentUserService.getCurrentUser();

        ticketAccessService.validateAssignmentAccess(currentUser);

        Ticket ticket = getTicketOrThrow(id);

        User assignee = userRepository
                .findById(request.assigneeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found: " + request.assigneeId()
                        ));

        if (assignee.getRole() != UserRole.ENGINEER) {

            throw new IllegalArgumentException(
                    "Tickets can only be assigned to engineers"
            );
        }

        ticket.assignTo(assignee);

        Ticket updatedTicket = ticketRepository.save(ticket);

        return TicketResponse.from(updatedTicket);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TicketResponse> searchTickets(
            TicketStatus status,
            TicketPriority priority,
            String keyword,
            Pageable pageable) {

        User currentUser = currentUserService.getCurrentUser();

        Specification<Ticket> specification =
                TicketSpecification.visibleTo(currentUser)

                        .and(TicketSpecification.hasStatus(status))

                        .and(TicketSpecification.hasPriority(priority))

                        .and(TicketSpecification.titleContains(keyword));

        Page<Ticket> tickets =
                ticketRepository.findAll(
                        specification,
                        pageable
                );

        return tickets.map(TicketResponse::from);
    }

    // HELPER METHOD TO FIND A TICKET
    private Ticket getTicketOrThrow(Long id) {

        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ticket not found: " + id
                ));
    }
}
