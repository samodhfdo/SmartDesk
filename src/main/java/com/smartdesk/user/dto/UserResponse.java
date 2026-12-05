
package com.smartdesk.user.dto;

import com.smartdesk.user.User;
import com.smartdesk.user.UserRole;

public record UserResponse(

        Long id,
        String fullName,
        String email,
        UserRole role

) {

    public static UserResponse from(User user) {

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
