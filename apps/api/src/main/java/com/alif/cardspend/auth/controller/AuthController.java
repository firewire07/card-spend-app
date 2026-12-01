package com.alif.cardspend.auth.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alif.cardspend.auth.dto.AuthResponse;
import com.alif.cardspend.auth.dto.AuthResult;
import com.alif.cardspend.auth.dto.LoginRequest;
import com.alif.cardspend.auth.service.AuthService;
import com.alif.cardspend.auth.web.RefreshCookieFactory;
import com.alif.cardspend.common.exception.UnauthorizedException;
import com.alif.cardspend.common.web.ApiPaths;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiPaths.AUTH)
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Sign in, refresh the access token, sign out")
@SecurityRequirements
public class AuthController {

    private static final String REFRESH_COOKIE = "${auth.refresh.cookie-name}";

    private final AuthService auth;
    private final RefreshCookieFactory cookies;

    @PostMapping("/login")
    @Operation(summary = "Sign in", description = "Returns an access token and sets the refresh token cookie.")
    @ApiResponse(responseCode = "200", description = "Signed in")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Wrong email or password")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return withRefreshCookie(auth.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Get a new access token", description = "Rotates the refresh token cookie.")
    @ApiResponse(responseCode = "200", description = "New tokens issued")
    @ApiResponse(responseCode = "401", description = "Refresh token missing, expired or already used")
    public ResponseEntity<AuthResponse> refresh(@CookieValue(name = REFRESH_COOKIE, required = false) String raw) {
        if (raw == null || raw.isBlank()) {
            throw new UnauthorizedException("INVALID_REFRESH_TOKEN", "Session expired. Sign in again.");
        }
        return withRefreshCookie(auth.refresh(raw));
    }

    @PostMapping("/logout")
    @Operation(summary = "Sign out", description = "Revokes the refresh token and clears its cookie.")
    @ApiResponse(responseCode = "204", description = "Signed out")
    public ResponseEntity<Void> logout(@CookieValue(name = REFRESH_COOKIE, required = false) String raw) {
        if (raw != null && !raw.isBlank()) {
            auth.logout(raw);
        }
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookies.clear().toString())
                .build();
    }

    private ResponseEntity<AuthResponse> withRefreshCookie(AuthResult result) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookies.create(result.refreshToken()).toString())
                .body(result.body());
    }
}
