
package com.smartdesk.ticket;

import com.smartdesk.user.User;
import com.smartdesk.user.UserRole;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class TicketAccessService {

    public boolean canView(Ticket ticket, User user) {

        if (user.getRole() == UserRole.ADMIN) {
            return true;
        }

        boolean isReporter = ticket.getReporter()
                .getId()
                .equals(user.getId());

        boolean isAssignee = ticket.getAssignee() != null
                && ticket.getAssignee()
                .getId()
                .equals(user.getId());

        return switch (user.getRole()) {

            case EMPLOYEE -> isReporter;

            case ENGINEER -> isReporter || isAssignee;

            case ADMIN -> true;
        };
    }

    public void validateViewAccess(Ticket ticket, User user) {

        if (!canView(ticket, user)) {

            throw new AccessDeniedException(
                    "You do not have permission to view this ticket"
            );
        }
    }
}
