package com.aimock.interview.auth;

import com.aimock.interview.auth.domain.RefreshToken;
import com.aimock.interview.auth.dto.AuthResponse;
import com.aimock.interview.auth.dto.RegisterRequest;
import com.aimock.interview.auth.service.AuthServiceImpl;
import com.aimock.interview.auth.service.RefreshTokenService;
import com.aimock.interview.common.audit.AuditService;
import com.aimock.interview.common.exception.DuplicateResourceException;
import com.aimock.interview.security.JwtService;
import com.aimock.interview.user.domain.Role;
import com.aimock.interview.user.domain.User;
import com.aimock.interview.user.dto.UserResponse;
import com.aimock.interview.user.mapper.UserMapper;
import com.aimock.interview.user.repository.RoleRepository;
import com.aimock.interview.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;
    @Mock private RefreshTokenService refreshTokenService;
    @Mock private UserMapper userMapper;
    @Mock private AuditService auditService;

    @InjectMocks private AuthServiceImpl authService;

    @Test
    void register_withExistingEmail_throwsAndDoesNotSave() {
        when(userRepository.existsByEmailIgnoreCase("ada@interview.local")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(
                new RegisterRequest("Ada Lovelace", "ada@interview.local", "password1")))
                .isInstanceOf(DuplicateResourceException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_success_persistsUserAndReturnsTokens() {
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(roleRepository.findByName(Role.USER))
                .thenReturn(Optional.of(Role.builder().id(1L).name(Role.USER).build()));
        when(passwordEncoder.encode("password1")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(10L);
            return u;
        });
        when(jwtService.generateAccessToken(any())).thenReturn("access-token");
        when(jwtService.getAccessTokenTtlSeconds()).thenReturn(900L);
        when(refreshTokenService.create(any(User.class)))
                .thenReturn(RefreshToken.builder().token("refresh-token").build());
        when(userMapper.toResponse(any(User.class)))
                .thenReturn(new UserResponse(10L, "Ada Lovelace", "ada@interview.local",
                        Set.of("ROLE_USER"), true, Instant.now()));

        AuthResponse response = authService.register(
                new RegisterRequest("Ada Lovelace", "ada@interview.local", "password1"));

        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.refreshToken()).isEqualTo("refresh-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isEqualTo(900L);
        assertThat(response.user().email()).isEqualTo("ada@interview.local");

        verify(passwordEncoder).encode("password1");
        verify(userRepository).save(any(User.class));
        verify(auditService).record(eq("USER_REGISTERED"), eq("User"), anyString(), anyString());
    }
}
