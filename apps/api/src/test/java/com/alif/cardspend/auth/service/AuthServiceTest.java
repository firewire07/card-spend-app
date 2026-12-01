package com.alif.cardspend.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.alif.cardspend.auth.dto.AuthResult;
import com.alif.cardspend.auth.dto.LoginRequest;
import com.alif.cardspend.common.exception.UnauthorizedException;
import com.alif.cardspend.support.TestData;
import com.alif.cardspend.user.entity.User;
import com.alif.cardspend.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository users;
    @Mock
    private PasswordEncoder encoder;
    @Mock
    private TokenService tokens;
    @Mock
    private RefreshTokenService refreshTokens;

    @InjectMocks
    private AuthService authService;

    private final User user = TestData.user("stored-hash");

    @Test
    void loginIssuesBothTokensForTheRightPassword() {
        when(users.findByEmail("demo@example.com")).thenReturn(Optional.of(user));
        when(encoder.matches("secret", "stored-hash")).thenReturn(true);
        when(tokens.createAccessToken(user)).thenReturn("access-token");
        when(tokens.accessTtlSeconds()).thenReturn(900L);
        when(refreshTokens.issue(user)).thenReturn("refresh-token");

        AuthResult result = authService.login(new LoginRequest(" Demo@Example.com ", "secret"));

        assertThat(result.body().accessToken()).isEqualTo("access-token");
        assertThat(result.body().user().email()).isEqualTo("demo@example.com");
        assertThat(result.refreshToken()).isEqualTo("refresh-token");
    }

    @Test
    void wrongPasswordIs401() {
        when(users.findByEmail("demo@example.com")).thenReturn(Optional.of(user));
        when(encoder.matches("wrong", "stored-hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("demo@example.com", "wrong")))
                .isInstanceOf(UnauthorizedException.class)
                .hasFieldOrPropertyWithValue("code", "INVALID_CREDENTIALS");
        verify(refreshTokens, never()).issue(any());
    }

    @Test
    void unknownEmailStillChecksAPasswordAndGivesTheSameError() {
        when(users.findByEmail("nobody@example.com")).thenReturn(Optional.empty());
        when(encoder.encode(anyString())).thenReturn("dummy-hash");

        assertThatThrownBy(() -> authService.login(new LoginRequest("nobody@example.com", "secret")))
                .isInstanceOf(UnauthorizedException.class)
                .hasFieldOrPropertyWithValue("code", "INVALID_CREDENTIALS");
        verify(encoder).matches(eq("secret"), eq("dummy-hash"));
    }
}
