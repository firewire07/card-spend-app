package com.alif.cardspend.auth.web;

import java.time.Duration;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import com.alif.cardspend.auth.config.AuthProperties;
import com.alif.cardspend.common.web.ApiPaths;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RefreshCookieFactory {

    private final AuthProperties props;

    public ResponseCookie create(String raw) {
        return build(raw, props.refresh().ttl());
    }

    public ResponseCookie clear() {
        return build("", Duration.ZERO);
    }

    private ResponseCookie build(String value, Duration maxAge) {
        return ResponseCookie.from(props.refresh().cookieName(), value)
                .httpOnly(true)
                .secure(props.refresh().cookieSecure())
                .sameSite("Strict")
                .path(ApiPaths.AUTH)
                .maxAge(maxAge)
                .build();
    }
}
