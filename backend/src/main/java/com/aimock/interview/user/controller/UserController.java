package com.aimock.interview.user.controller;

import com.aimock.interview.common.dto.ApiResponse;
import com.aimock.interview.user.dto.ChangePasswordRequest;
import com.aimock.interview.user.dto.UpdateProfileRequest;
import com.aimock.interview.user.dto.UserResponse;
import com.aimock.interview.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Self-service profile management")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Get the currently authenticated user's profile")
    @GetMapping("/me")
    public ApiResponse<UserResponse> getCurrentUser(Authentication authentication) {
        return ApiResponse.ok(userService.getCurrentUser(authentication.getName()));
    }

    @Operation(summary = "Update the current user's profile")
    @PutMapping("/me")
    public ApiResponse<UserResponse> updateProfile(Authentication authentication,
                                                   @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok(userService.updateProfile(authentication.getName(), request), "Profile updated");
    }

    @Operation(summary = "Change the current user's password")
    @PostMapping("/me/change-password")
    public ApiResponse<Void> changePassword(Authentication authentication,
                                            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(authentication.getName(), request);
        return ApiResponse.message("Password changed successfully");
    }
}
