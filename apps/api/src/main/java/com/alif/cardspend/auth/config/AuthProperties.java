package com.alif.cardspend.auth.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "auth")
public record AuthProperties(Jwt jwt, Refresh refresh) {

    public record Jwt(String secret, Duration accessTtl) {
    }

    public record Refresh(Duration ttl, String cookieName, boolean cookieSecure) {
    }
}
