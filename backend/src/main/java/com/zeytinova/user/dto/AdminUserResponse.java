package com.zeytinova.user.dto;

import com.zeytinova.user.User;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public record AdminUserResponse(
        UUID id, String email, String fullName, String role, boolean enabled, boolean locked, Instant createdAt) {

    public static AdminUserResponse from(User user, Clock clock) {
        return new AdminUserResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole().name(),
                user.isEnabled(), user.isLocked(clock.instant()), user.getCreatedAt());
    }
}
