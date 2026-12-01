package com.alif.cardspend.auth.dto;

public record AuthResult(AuthResponse body, String refreshToken) {
}
