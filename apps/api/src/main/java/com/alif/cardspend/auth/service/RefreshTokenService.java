package com.alif.cardspend.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alif.cardspend.auth.config.AuthProperties;
import com.alif.cardspend.auth.entity.RefreshToken;
import com.alif.cardspend.auth.repository.RefreshTokenRepository;
import com.alif.cardspend.common.exception.UnauthorizedException;
import com.alif.cardspend.user.entity.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokens;
    private final AuthProperties props;
    private final Clock clock;

    @Transactional
    public String issue(User user) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        refreshTokens.save(new RefreshToken(user, hash(raw), Instant.now(clock).plus(props.refresh().ttl())));
        return raw;
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public User rotate(String raw) {
        Instant now = Instant.now(clock);
        RefreshToken token = refreshTokens.findByTokenHash(hash(raw)).orElseThrow(RefreshTokenService::invalid);

        // A conditional update, so two requests with the same token cannot both rotate it.
        if (refreshTokens.revokeIfActive(token.getId(), now) == 1) {
            return token.getUser();
        }
        if (token.getRevokedAt() != null) {
            // A used token came back: someone holds a copy. End every session of this user.
            refreshTokens.revokeAllForUser(token.getUser().getId(), now);
            log.warn("Refresh token reuse detected for user {}", token.getUser().getId());
        }
        throw invalid();
    }

    @Transactional
    public void revoke(String raw) {
        refreshTokens.findByTokenHash(hash(raw))
                .ifPresent(token -> refreshTokens.revokeIfActive(token.getId(), Instant.now(clock)));
    }

    private static UnauthorizedException invalid() {
        return new UnauthorizedException("INVALID_REFRESH_TOKEN", "Session expired. Sign in again.");
    }

    static String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
