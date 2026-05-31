package com.aimock.interview.user.service;

import com.aimock.interview.auth.repository.RefreshTokenRepository;
import com.aimock.interview.common.audit.AuditService;
import com.aimock.interview.common.dto.PageResponse;
import com.aimock.interview.common.exception.BadRequestException;
import com.aimock.interview.common.exception.ResourceNotFoundException;
import com.aimock.interview.user.domain.Role;
import com.aimock.interview.user.domain.User;
import com.aimock.interview.user.dto.ChangePasswordRequest;
import com.aimock.interview.user.dto.UpdateProfileRequest;
import com.aimock.interview.user.dto.UserResponse;
import com.aimock.interview.user.mapper.UserMapper;
import com.aimock.interview.user.repository.RoleRepository;
import com.aimock.interview.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        return userMapper.toResponse(getEntityByEmail(email));
    }

    @Override
    @Transactional
    public UserResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = getEntityByEmail(email);
        user.setFullName(request.fullName().trim());
        // change is flushed by JPA dirty checking on commit
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = getEntityByEmail(email);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        // Invalidate existing sessions so they must re-authenticate.
        refreshTokenRepository.revokeAllForUser(user.getId());
        auditService.record("PASSWORD_CHANGED", "User", String.valueOf(user.getId()), null);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> listUsers(String query, Pageable pageable) {
        Page<User> page = (query == null || query.isBlank())
                ? userRepository.findAll(pageable)
                : userRepository.search(query.trim(), pageable);
        return PageResponse.from(page.map(userMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "users", key = "#id")
    public UserResponse getById(Long id) {
        return userMapper.toResponse(getEntityById(id));
    }

    @Override
    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public UserResponse setEnabled(Long id, boolean enabled) {
        User user = getEntityById(id);
        user.setEnabled(enabled);
        if (!enabled) {
            refreshTokenRepository.revokeAllForUser(id);
        }
        auditService.record(enabled ? "USER_ENABLED" : "USER_DISABLED", "User", String.valueOf(id), null);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public UserResponse updateRoles(Long id, Set<String> roleNames) {
        User user = getEntityById(id);
        Set<Role> roles = roleNames.stream()
                .map(name -> roleRepository.findByName(name)
                        .orElseThrow(() -> new BadRequestException("Unknown role: " + name)))
                .collect(Collectors.toSet());
        user.getRoles().clear();
        user.getRoles().addAll(roles);
        // Role changes affect authority claims; force token refresh.
        refreshTokenRepository.revokeAllForUser(id);
        auditService.record("USER_ROLES_UPDATED", "User", String.valueOf(id), "roles=" + roleNames);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public void deleteUser(Long id) {
        User user = getEntityById(id);
        userRepository.delete(user);
        auditService.record("USER_DELETED", "User", String.valueOf(id), null);
        log.info("Deleted user id={}", id);
    }

    private User getEntityByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    private User getEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }
}
