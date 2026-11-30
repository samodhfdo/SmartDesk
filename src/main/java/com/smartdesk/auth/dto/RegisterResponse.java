
package com.smartdesk.auth.dto;

import com.smartdesk.user.UserRole;

public record RegisterResponse(

        Long id,
        String fullName,
        String email,
        UserRole role,
        String message

) {
}
