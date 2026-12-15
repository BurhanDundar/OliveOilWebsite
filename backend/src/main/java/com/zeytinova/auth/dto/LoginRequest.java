package com.zeytinova.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "E-posta zorunludur") @Size(max = 254) String email,
        @NotBlank(message = "Şifre zorunludur") @Size(max = 72) String password) {
}
