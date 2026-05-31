package com.aimock.interview.user.dto;

import jakarta.validation.constraints.NotNull;

/** Admin payload to enable/disable a user account. */
public record UpdateUserStatusRequest(

        @NotNull(message = "enabled is required")
        Boolean enabled
) {
}
