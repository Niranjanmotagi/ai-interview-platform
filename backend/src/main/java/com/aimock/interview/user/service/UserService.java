package com.aimock.interview.user.service;

import com.aimock.interview.common.dto.PageResponse;
import com.aimock.interview.user.dto.ChangePasswordRequest;
import com.aimock.interview.user.dto.UpdateProfileRequest;
import com.aimock.interview.user.dto.UserResponse;
import org.springframework.data.domain.Pageable;

import java.util.Set;

public interface UserService {

    // ----- self-service (authenticated user) -----
    UserResponse getCurrentUser(String email);

    UserResponse updateProfile(String email, UpdateProfileRequest request);

    void changePassword(String email, ChangePasswordRequest request);

    // ----- administration -----
    PageResponse<UserResponse> listUsers(String query, Pageable pageable);

    UserResponse getById(Long id);

    UserResponse setEnabled(Long id, boolean enabled);

    UserResponse updateRoles(Long id, Set<String> roleNames);

    void deleteUser(Long id);
}
