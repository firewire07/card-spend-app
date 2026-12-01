package com.alif.cardspend.user.dto;

import java.util.UUID;

import com.alif.cardspend.user.entity.User;

public record UserResponse(UUID id, String email) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail());
    }
}
