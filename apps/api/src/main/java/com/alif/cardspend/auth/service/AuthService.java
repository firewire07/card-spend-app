package com.alif.cardspend.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alif.cardspend.auth.dto.AuthResponse;
import com.alif.cardspend.auth.dto.AuthResult;
import com.alif.cardspend.auth.dto.LoginRequest;
import com.alif.cardspend.common.exception.UnauthorizedException;
import com.alif.cardspend.user.dto.UserResponse;
import com.alif.cardspend.user.entity.User;
import com.alif.cardspend.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private final RefreshTokenService refreshTokens;

    private String unknownUserHash;

    @Transactional
    public AuthResult login(LoginRequest request) {
        User user = users.findByEmail(User.normaliseEmail(request.email())).orElse(null);
        // Check a password even for an unknown email, so the response time does not reveal which emails exist.
        String hash = user != null ? user.getPasswordHash() : unknownUserHash();
        if (!encoder.matches(request.password(), hash) || user == null) {
            throw new UnauthorizedException("INVALID_CREDENTIALS", "Email or password is incorrect");
        }
        return issue(user);
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public AuthResult refresh(String raw) {
        return issue(refreshTokens.rotate(raw));
    }

    public void logout(String raw) {
        refreshTokens.revoke(raw);
    }

    private AuthResult issue(User user) {
        AuthResponse body = new AuthResponse(tokens.createAccessToken(user), tokens.accessTtlSeconds(),
                UserResponse.from(user));
        return new AuthResult(body, refreshTokens.issue(user));
    }

    private String unknownUserHash() {
        if (unknownUserHash == null) {
            unknownUserHash = encoder.encode("unknown-user");
        }
        return unknownUserHash;
    }
}
