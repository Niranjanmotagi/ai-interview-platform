package com.aimock.interview.auth.dto;

import com.aimock.interview.user.dto.UserResponse;

/** Returned by register / login / refresh. {@code expiresIn} is the access token TTL in seconds. */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserResponse user
) {

    public static AuthResponse of(String accessToken, String refreshToken, long expiresIn, UserResponse user) {
        return new AuthResponse(accessToken, refreshToken, "Bearer", expiresIn, user);
    }
}
