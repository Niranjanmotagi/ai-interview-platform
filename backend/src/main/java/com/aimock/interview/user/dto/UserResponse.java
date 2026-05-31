package com.aimock.interview.user.dto;

import java.time.Instant;
import java.util.Set;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Set<String> roles,
        boolean enabled,
        Instant createdAt
) {
}
