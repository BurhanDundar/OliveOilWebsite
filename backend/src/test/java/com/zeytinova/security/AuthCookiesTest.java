package com.zeytinova.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;

class AuthCookiesTest {

    private final AuthCookies cookies = new AuthCookies(new SecurityProperties(
            "a-secret-that-is-at-least-32-characters", Duration.ofMinutes(15), Duration.ofDays(7),
            true, "Strict", List.of("http://localhost:5173"), 10));

    @Test
    void accessCookieIsHttpOnlySecureAndSameSite() {
        ResponseCookie cookie = cookies.access("token");

        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.isSecure()).isTrue();
        assertThat(cookie.getSameSite()).isEqualTo("Strict");
        assertThat(cookie.getMaxAge()).isEqualTo(Duration.ofMinutes(15));
    }

    @Test
    void refreshCookieIsScopedToAuthEndpointsOnly() {
        assertThat(cookies.refresh("token").getPath()).isEqualTo("/api/v1/auth");
    }

    @Test
    void clearingExpiresTheCookieImmediately() {
        assertThat(cookies.clearRefresh().getMaxAge()).isEqualTo(Duration.ZERO);
        assertThat(cookies.clearAccess().getValue()).isEmpty();
    }
}
