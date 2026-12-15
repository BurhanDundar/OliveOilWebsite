package com.zeytinova.user;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** `app.admin.*`: ilk yönetici hesabı. İkisi de doluysa kullanılır; boşsa bootstrap devre dışıdır. */
@ConfigurationProperties("app.admin")
public record AdminBootstrapProperties(String email, String password) {

    boolean isConfigured() {
        return email != null && !email.isBlank() && password != null && !password.isBlank();
    }
}
