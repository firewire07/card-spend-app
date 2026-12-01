package com.alif.cardspend.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.alif.cardspend.auth.config.AuthProperties;
import com.alif.cardspend.auth.entity.RefreshToken;
import com.alif.cardspend.auth.repository.RefreshTokenRepository;
import com.alif.cardspend.common.exception.UnauthorizedException;
import com.alif.cardspend.support.TestData;
import com.alif.cardspend.user.entity.User;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-30T08:00:00Z");
    private static final AuthProperties PROPS = new AuthProperties(
            new AuthProperties.Jwt("unused", Duration.ofMinutes(15)),
            new AuthProperties.Refresh(Duration.ofDays(7), "refresh_token", false));

    @Mock
    private RefreshTokenRepository repository;

    private RefreshTokenService service;
    private final User user = TestData.user("hash");

    @BeforeEach
    void setUp() {
        service = new RefreshTokenService(repository, PROPS, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void issueStoresOnlyTheHashOfTheToken() {
        String raw = service.issue(user);

        ArgumentCaptor<RefreshToken> saved = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getTokenHash()).isEqualTo(RefreshTokenService.hash(raw)).isNotEqualTo(raw);
        assertThat(saved.getValue().getExpiresAt()).isEqualTo(NOW.plus(Duration.ofDays(7)));
    }

    @Test
    void rotateRevokesAnActiveTokenAndReturnsItsUser() {
        RefreshToken token = stored(null);
        when(repository.revokeIfActive(token.getId(), NOW)).thenReturn(1);

        assertThat(service.rotate("raw")).isSameAs(user);
        verify(repository, never()).revokeAllForUser(any(), any());
    }

    @Test
    void reusingARevokedTokenEndsEverySessionOfTheUser() {
        RefreshToken token = stored(NOW.minusSeconds(60));
        when(repository.revokeIfActive(token.getId(), NOW)).thenReturn(0);

        assertThatThrownBy(() -> service.rotate("raw"))
                .isInstanceOf(UnauthorizedException.class)
                .hasFieldOrPropertyWithValue("code", "INVALID_REFRESH_TOKEN");
        verify(repository).revokeAllForUser(TestData.USER_ID, NOW);
    }

    @Test
    void expiredTokenIsRejectedWithoutEndingOtherSessions() {
        RefreshToken token = stored(null);
        when(repository.revokeIfActive(token.getId(), NOW)).thenReturn(0);

        assertThatThrownBy(() -> service.rotate("raw")).isInstanceOf(UnauthorizedException.class);
        verify(repository, never()).revokeAllForUser(any(), any());
    }

    @Test
    void unknownTokenIsRejected() {
        when(repository.findByTokenHash(RefreshTokenService.hash("raw"))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.rotate("raw")).isInstanceOf(UnauthorizedException.class);
    }

    private RefreshToken stored(Instant revokedAt) {
        RefreshToken token = new RefreshToken(user, RefreshTokenService.hash("raw"), NOW.plus(Duration.ofDays(1)));
        ReflectionTestUtils.setField(token, "id", TestData.TRANSACTION_ID);
        ReflectionTestUtils.setField(token, "revokedAt", revokedAt);
        when(repository.findByTokenHash(RefreshTokenService.hash("raw"))).thenReturn(Optional.of(token));
        return token;
    }
}
