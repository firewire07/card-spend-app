package com.alif.cardspend.auth.dto;

import com.alif.cardspend.user.dto.UserResponse;

public record AuthResponse(String accessToken, long expiresIn, UserResponse user) {
}
