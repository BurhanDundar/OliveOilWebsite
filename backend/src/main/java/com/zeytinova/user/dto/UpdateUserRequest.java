package com.zeytinova.user.dto;

import com.zeytinova.user.Role;
import jakarta.validation.constraints.AssertTrue;

/** Yalnızca gönderilen (null olmayan) alanlar değişir. */
public record UpdateUserRequest(Boolean enabled, Role role) {

    @AssertTrue(message = "Değiştirilecek en az bir alan gönderilmelidir.")
    boolean isAnyFieldPresent() {
        return enabled != null || role != null;
    }
}
