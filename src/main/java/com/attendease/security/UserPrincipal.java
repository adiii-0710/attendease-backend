package com.attendease.security;

import com.attendease.entity.UserRole;
import java.util.UUID;

public record UserPrincipal(UUID userId, UserRole role) {}
