package com.zeytinova.security;

import java.time.Duration;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/** Kimlik doğrulama çerezlerinin tek üretim noktası: HttpOnly, Secure (ayarlanabilir) ve SameSite. */
@Component
public class AuthCookies {

    public static final String ACCESS_TOKEN = "access_token";
    public static final String REFRESH_TOKEN = "refresh_token";

    static final String API_PATH = "/api";
    static final String AUTH_PATH = "/api/v1/auth";

    private final SecurityProperties properties;

    AuthCookies(SecurityProperties properties) {
        this.properties = properties;
    }

    public ResponseCookie access(String token) {
        return build(ACCESS_TOKEN, token, API_PATH, properties.accessTokenTtl());
    }

    /** Refresh token yalnızca auth uç noktalarına gönderilir. */
    public ResponseCookie refresh(String token) {
        return build(REFRESH_TOKEN, token, AUTH_PATH, properties.refreshTokenTtl());
    }

    public ResponseCookie clearAccess() {
        return build(ACCESS_TOKEN, "", API_PATH, Duration.ZERO);
    }

    public ResponseCookie clearRefresh() {
        return build(REFRESH_TOKEN, "", AUTH_PATH, Duration.ZERO);
    }

    private ResponseCookie build(String name, String value, String path, Duration maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(properties.cookieSecure())
                .sameSite(properties.cookieSameSite())
                .path(path)
                .maxAge(maxAge)
                .build();
    }
}
