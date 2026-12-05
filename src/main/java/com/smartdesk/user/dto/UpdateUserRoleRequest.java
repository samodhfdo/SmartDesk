
package com.smartdesk.user.dto;

import com.smartdesk.user.UserRole;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(

        @NotNull
        UserRole role

) {
}
