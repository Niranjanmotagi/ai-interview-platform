package com.aimock.interview.auth.service;

import com.aimock.interview.auth.domain.RefreshToken;
import com.aimock.interview.auth.dto.AuthResponse;
import com.aimock.interview.auth.dto.LoginRequest;
import com.aimock.interview.auth.dto.RegisterRequest;
import com.aimock.interview.common.audit.AuditService;
import com.aimock.interview.common.exception.DuplicateResourceException;
import com.aimock.interview.common.exception.ResourceNotFoundException;
import com.aimock.interview.security.JwtService;
import com.aimock.interview.security.SecurityUser;
import com.aimock.interview.user.domain.Role;
import com.aimock.interview.user.domain.User;
import com.aimock.interview.user.mapper.UserMapper;
import com.aimock.interview.user.repository.RoleRepository;
import com.aimock.interview.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserMapper userMapper;
    private final AuditService auditService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }

        Role userRole = roleRepository.findByName(Role.USER)
                .orElseThrow(() -> new IllegalStateException("Default role missing: " + Role.USER));

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .enabled(true)
                .accountNonLocked(true)
                .build();
        user.addRole(userRole);

        user = userRepository.save(user);
        auditService.record("USER_REGISTERED", "User", String.valueOf(user.getId()), "email=" + email);
        log.info("Registered new user {}", email);

        return buildAuthResponse(user);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        SecurityUser principal = (SecurityUser) authentication.getPrincipal();
        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", principal.getUsername()));

        auditService.record("USER_LOGIN", "User", String.valueOf(user.getId()), "email=" + user.getEmail());
        return buildAuthResponse(user);
    }

    @Override
    @Transactional
    public AuthResponse refresh(String refreshTokenValue) {
        RefreshToken current = refreshTokenService.validate(refreshTokenValue);
        User user = current.getUser();
        RefreshToken rotated = refreshTokenService.rotate(current);

        String accessToken = jwtService.generateAccessToken(SecurityUser.from(user));
        return AuthResponse.of(accessToken, rotated.getToken(),
                jwtService.getAccessTokenTtlSeconds(), userMapper.toResponse(user));
    }

    @Override
    @Transactional
    public void logout(String refreshTokenValue) {
        refreshTokenService.revoke(refreshTokenValue);
    }

    private AuthResponse buildAuthResponse(User user) {
        SecurityUser securityUser = SecurityUser.from(user);
        String accessToken = jwtService.generateAccessToken(securityUser);
        RefreshToken refreshToken = refreshTokenService.create(user);
        return AuthResponse.of(accessToken, refreshToken.getToken(),
                jwtService.getAccessTokenTtlSeconds(), userMapper.toResponse(user));
    }
}
