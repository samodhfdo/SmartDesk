
package com.smartdesk.ticket;

import com.smartdesk.user.User;
import com.smartdesk.user.UserRole;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class TicketAccessService {

    public boolean canView(Ticket ticket, User user) {

        return switch (user.getRole()) {

            case ADMIN -> true;

            case EMPLOYEE -> isReporter(ticket, user);

            case ENGINEER -> isReporter(ticket, user)
                    || isAssignee(ticket, user);
        };
    }

    public void validateViewAccess(Ticket ticket, User user) {

        if (!canView(ticket, user)) {
            throw new AccessDeniedException(
                    "You do not have permission to view this ticket"
            );
        }
    }

    public void validateEditAccess(Ticket ticket, User user) {

        if (user.getRole() == UserRole.ADMIN) {
            return;
        }

        if (!isReporter(ticket, user)
                || ticket.getStatus() != TicketStatus.OPEN) {

            throw new AccessDeniedException(
                    "You can only edit your own open tickets"
            );
        }
    }

    public void validateStatusUpdateAccess(
            Ticket ticket, User user) {

        if (user.getRole() == UserRole.ADMIN) {
            return;
        }

        if (user.getRole() == UserRole.ENGINEER
                && isAssignee(ticket, user)) {
            return;
        }

        throw new AccessDeniedException(
                "You cannot update this ticket's status"
        );
    }

    public void validateAssignmentAccess(User user) {

        if (user.getRole() != UserRole.ADMIN) {

            throw new AccessDeniedException(
                    "Only administrators can assign tickets"
            );
        }
    }

    private boolean isReporter(Ticket ticket, User user) {

        return ticket.getReporter()
                .getId()
                .equals(user.getId());
    }

    private boolean isAssignee(Ticket ticket, User user) {

        return ticket.getAssignee() != null
                && ticket.getAssignee()
                .getId()
                .equals(user.getId());
    }
}
