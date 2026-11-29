package com.attendease.dto;

import com.attendease.entity.AppUser;
import com.attendease.entity.UserRole;
import java.util.UUID;

public record CurrentUserResponse(UUID id, String name, String email, UserRole role) {
    public static CurrentUserResponse from(AppUser user) {
        return new CurrentUserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
