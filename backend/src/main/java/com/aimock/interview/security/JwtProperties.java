package com.aimock.interview.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Strongly-typed JWT configuration, bound from the {@code app.jwt.*} properties.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    /** Base64-encoded HMAC secret; must decode to at least 256 bits (32 bytes). */
    private String secret;

    /** Access token lifetime. */
    private Duration accessTokenTtl = Duration.ofMinutes(15);

    /** Refresh token lifetime. */
    private Duration refreshTokenTtl = Duration.ofDays(7);

    /** Token issuer claim; also required on validation. */
    private String issuer = "ai-interview-platform";
}
