
package com.smartdesk.user;

import com.smartdesk.common.ResourceNotFoundException;
import com.smartdesk.security.CurrentUserService;
import com.smartdesk.ticket.TicketRepository;
import com.smartdesk.user.dto.UserResponse;
import com.smartdesk.user.dto.UpdateUserRoleRequest;

import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@PreAuthorize("hasRole('ADMIN')")
public class UserService {

    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final TicketRepository ticketRepository;

    public UserService(
            UserRepository userRepository,
            CurrentUserService currentUserService,
            TicketRepository ticketRepository) {

        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {

        return userRepository
                .findAll(Sort.by("fullName").ascending())
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findEngineers() {

        return userRepository
                .findByRoleOrderByFullNameAsc(
                        UserRole.ENGINEER
                )
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    public UserResponse updateRole(
            Long id, UpdateUserRoleRequest request) {

        User currentUser =
                currentUserService.getCurrentUser();

        if (currentUser.getRole() != UserRole.ADMIN) {

            throw new AccessDeniedException(
                    "Only administrators can manage user roles"
            );
        }

        User targetUser = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found: " + id
                        ));

        UserRole newRole = request.role();

        if (targetUser.getRole() == newRole) {
            return UserResponse.from(targetUser);
        }

        if (currentUser.getId().equals(targetUser.getId())) {

            throw new IllegalArgumentException(
                    "You cannot change your own role"
            );
        }

        if (targetUser.getRole() == UserRole.ENGINEER
                && newRole != UserRole.ENGINEER
                && ticketRepository.existsByAssignee_Id(id)) {

            throw new IllegalArgumentException(
                    "Reassign this engineer's tickets before changing their role"
            );
        }

        targetUser.updateRole(newRole);

        User updatedUser =
                userRepository.save(targetUser);

        return UserResponse.from(updatedUser);
    }
}
