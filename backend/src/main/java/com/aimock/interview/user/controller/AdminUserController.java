package com.aimock.interview.user.controller;

import com.aimock.interview.common.dto.ApiResponse;
import com.aimock.interview.common.dto.PageResponse;
import com.aimock.interview.user.dto.UpdateRolesRequest;
import com.aimock.interview.user.dto.UpdateUserStatusRequest;
import com.aimock.interview.user.dto.UserResponse;
import com.aimock.interview.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Administrative user management. Secured both by the URL rule in
 * {@code SecurityConfig} (/api/v1/admin/**) and method-level {@code @PreAuthorize}.
 */
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin: Users", description = "User administration (ADMIN only)")
@SecurityRequirement(name = "bearerAuth")
public class AdminUserController {

    private final UserService userService;

    @Operation(summary = "List/search users (paginated)")
    @GetMapping
    public ApiResponse<PageResponse<UserResponse>> list(
            @RequestParam(required = false) String query,
            @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return ApiResponse.ok(userService.listUsers(query, pageable));
    }

    @Operation(summary = "Get a single user by id")
    @GetMapping("/{id}")
    public ApiResponse<UserResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(userService.getById(id));
    }

    @Operation(summary = "Enable or disable a user account")
    @PatchMapping("/{id}/status")
    public ApiResponse<UserResponse> setStatus(@PathVariable Long id,
                                               @Valid @RequestBody UpdateUserStatusRequest request) {
        return ApiResponse.ok(userService.setEnabled(id, request.enabled()), "User status updated");
    }

    @Operation(summary = "Replace a user's roles")
    @PutMapping("/{id}/roles")
    public ApiResponse<UserResponse> setRoles(@PathVariable Long id,
                                              @Valid @RequestBody UpdateRolesRequest request) {
        return ApiResponse.ok(userService.updateRoles(id, request.roles()), "User roles updated");
    }

    @Operation(summary = "Delete a user")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return ApiResponse.message("User deleted");
    }
}
