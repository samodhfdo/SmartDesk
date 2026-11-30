
package com.smartdesk.auth.dto;

import com.smartdesk.user.UserRole;

public record LoginResponse(

        String token,
        String tokenType,
        Long userId,
        String fullName,
        String email,
        UserRole role

) {
}
