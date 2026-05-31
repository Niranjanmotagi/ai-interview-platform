package com.aimock.interview.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    // 50-byte decoded secret (>= 256 bits required for HS256)
    private static final String SECRET =
            "dGVzdC1zZWNyZXQtMDEyMzQ1Njc4OWFiY2RlZmdoaWprbG1ub3BxcnN0dXZ3eHl6MDE=";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties();
        props.setSecret(SECRET);
        props.setAccessTokenTtl(Duration.ofMinutes(15));
        props.setRefreshTokenTtl(Duration.ofDays(7));
        props.setIssuer("ai-interview-platform");
        jwtService = new JwtService(props);
    }

    private SecurityUser sampleUser() {
        return new SecurityUser(1L, "ada@interview.local", "hash", true, true,
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Test
    @DisplayName("generates a token that parses back to the same subject, uid and roles")
    void generateAndParse() {
        String token = jwtService.generateAccessToken(sampleUser());
        assertThat(token).isNotBlank();

        Claims claims = jwtService.parse(token);
        assertThat(claims.getSubject()).isEqualTo("ada@interview.local");
        assertThat(claims.getIssuer()).isEqualTo("ai-interview-platform");
        assertThat(((Number) claims.get(JwtService.CLAIM_UID)).longValue()).isEqualTo(1L);
        assertThat(jwtService.extractAuthorities(claims))
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_USER");
    }

    @Test
    @DisplayName("rejects a tampered token signature")
    void rejectTamperedToken() {
        String token = jwtService.generateAccessToken(sampleUser());
        String tampered = token.substring(0, token.length() - 2) + "xy";
        assertThatThrownBy(() -> jwtService.parse(tampered)).isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("rejects a token signed for a different issuer")
    void rejectWrongIssuer() {
        JwtProperties otherProps = new JwtProperties();
        otherProps.setSecret(SECRET);
        otherProps.setIssuer("some-other-issuer");
        String foreignToken = new JwtService(otherProps).generateAccessToken(sampleUser());

        assertThatThrownBy(() -> jwtService.parse(foreignToken)).isInstanceOf(JwtException.class);
    }
}
