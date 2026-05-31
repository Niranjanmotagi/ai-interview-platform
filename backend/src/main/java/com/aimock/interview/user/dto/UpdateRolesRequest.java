package com.aimock.interview.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

/** Admin payload to replace a user's role set (e.g. {@code ["ROLE_USER","ROLE_ADMIN"]}). */
public record UpdateRolesRequest(

        @NotEmpty(message = "At least one role is required")
        Set<@NotBlank String> roles
) {
}
