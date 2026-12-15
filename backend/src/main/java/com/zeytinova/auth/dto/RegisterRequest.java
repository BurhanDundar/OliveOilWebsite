package com.zeytinova.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "E-posta zorunludur")
        @Email(message = "Geçerli bir e-posta girin")
        @Size(max = 254, message = "E-posta çok uzun")
        String email,

        @NotBlank(message = "Ad soyad zorunludur")
        @Size(min = 2, max = 100, message = "Ad soyad 2-100 karakter olmalı")
        String fullName,

        // BCrypt en fazla 72 bayt işler; üstü sessizce kesileceği için sınır konur.
        @NotBlank(message = "Şifre zorunludur")
        @Size(min = 10, max = 72, message = "Şifre 10-72 karakter olmalı")
        String password) {
}
