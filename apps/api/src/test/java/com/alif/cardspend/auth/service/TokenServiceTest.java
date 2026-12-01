package com.alif.cardspend.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.test.util.ReflectionTestUtils;

import com.alif.cardspend.auth.config.AuthProperties;
import com.alif.cardspend.auth.config.JwtConfig;
import com.alif.cardspend.support.TestData;

class TokenServiceTest {

    private static final String SECRET = "a-test-secret-that-is-at-least-32-bytes-long";

    @Test
    void accessTokenCarriesTheUserAndExpiresAfterTheTtl() {
        Instant now = Instant.now();
        JwtConfig config = new JwtConfig(props(SECRET));
        TokenService tokens = new TokenService(encoder(config), props(SECRET), Clock.fixed(now, ZoneOffset.UTC));

        Jwt jwt = decoder(config).decode(tokens.createAccessToken(TestData.user("hash")));

        assertThat(jwt.getSubject()).isEqualTo(TestData.USER_ID.toString());
        assertThat(jwt.getClaimAsString("email")).isEqualTo("demo@example.com");
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofMinutes(15));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtConfig config = new JwtConfig(props(SECRET));
        Clock anHourAgo = Clock.fixed(Instant.now().minus(Duration.ofHours(1)), ZoneOffset.UTC);
        String token = new TokenService(encoder(config), props(SECRET), anHourAgo)
                .createAccessToken(TestData.user("hash"));

        assertThatThrownBy(() -> decoder(config).decode(token)).isInstanceOf(JwtValidationException.class);
    }

    @Test
    void shortSecretFailsAtStartup() {
        assertThatThrownBy(() -> new JwtConfig(props("too-short")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET");
    }

    private static AuthProperties props(String secret) {
        return new AuthProperties(new AuthProperties.Jwt(secret, Duration.ofMinutes(15)),
                new AuthProperties.Refresh(Duration.ofDays(7), "refresh_token", false));
    }

    private static JwtEncoder encoder(JwtConfig config) {
        return ReflectionTestUtils.invokeMethod(config, "jwtEncoder");
    }

    private static JwtDecoder decoder(JwtConfig config) {
        return ReflectionTestUtils.invokeMethod(config, "jwtDecoder");
    }
}
