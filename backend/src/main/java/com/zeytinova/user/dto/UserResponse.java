package com.zeytinova.user.dto;

import com.zeytinova.user.User;
import java.util.UUID;

/** Kullanıcının dışarı verilen görünümü; parola özeti ve iç alanlar yer almaz. */
public record UserResponse(UUID id, String email, String fullName, String role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole().name());
    }
}
