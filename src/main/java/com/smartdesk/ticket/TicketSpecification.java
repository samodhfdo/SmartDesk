
package com.smartdesk.ticket;

import org.springframework.data.jpa.domain.Specification;
import com.smartdesk.user.User;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.JoinType;

public class TicketSpecification {

    public static Specification<Ticket> hasStatus(
            TicketStatus status) {

        return (root, query, cb) ->
                status == null
                        ? cb.conjunction()
                        : cb.equal(root.get("status"), status);
    }

    public static Specification<Ticket> hasPriority(
            TicketPriority priority) {

        return (root, query, cb) ->
                priority == null
                        ? cb.conjunction()
                        : cb.equal(root.get("priority"), priority);
    }

    public static Specification<Ticket> titleContains(
            String keyword) {

        return (root, query, cb) ->
                keyword == null || keyword.isBlank()
                        ? cb.conjunction()
                        : cb.like(
                        cb.lower(root.get("title")),
                        "%" + keyword.toLowerCase().trim() + "%"
                );
    }

    public static Specification<Ticket> visibleTo(User user) {

        return (root, query, cb) -> {

            return switch (user.getRole()) {

                case ADMIN -> cb.conjunction();

                case EMPLOYEE -> cb.equal(
                        root.get("reporter").get("id"),
                        user.getId()
                );

                case ENGINEER -> cb.or(

                        cb.equal(
                                root.get("reporter").get("id"),
                                user.getId()
                        ),

                        cb.equal(
                                root.join("assignee", JoinType.LEFT)
                                        .get("id"),
                                user.getId()
                        )
                );
            };
        };
    }

}
