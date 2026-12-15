package com.zeytinova.security;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/** `app.security.*` ayarları; eksik/zayıf yapılandırmada uygulama açılışta hata verir. */
@Validated
@ConfigurationProperties("app.security")
public record SecurityProperties(
        @NotBlank @Size(min = 32, message = "JWT_SECRET en az 32 karakter olmalı") String jwtSecret,
        @DefaultValue("15m") @NotNull Duration accessTokenTtl,
        @DefaultValue("7d") @NotNull Duration refreshTokenTtl,
        @DefaultValue("true") boolean cookieSecure,
        @DefaultValue("Lax") @NotBlank String cookieSameSite,
        @DefaultValue("http://localhost:5173") @NotNull List<String> allowedOrigins,
        @DefaultValue("10") @Min(1) int authRequestsPerMinute) {
}
