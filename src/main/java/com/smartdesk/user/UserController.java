
package com.smartdesk.user;

import com.smartdesk.user.dto.UserResponse;
import com.smartdesk.user.dto.UpdateUserRoleRequest;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> findAll() {

        return userService.findAll();
    }

    @GetMapping("/engineers")
    public List<UserResponse> findEngineers() {

        return userService.findEngineers();
    }

    @PatchMapping("/{id}/role")
    public UserResponse updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRoleRequest request) {

        return userService.updateRole(id, request);
    }
}
