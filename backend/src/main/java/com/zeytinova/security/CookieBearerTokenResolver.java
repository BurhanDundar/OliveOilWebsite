package com.zeytinova.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;

/**
 * Access token'ı Authorization başlığı yerine HttpOnly çerezden okur.
 * Giriş/kayıt/yenileme uç noktalarında eski ya da bozuk bir çerez isteği engellemesin diye token aranmaz.
 */
class CookieBearerTokenResolver implements BearerTokenResolver {

    private static final String CURRENT_USER_PATH = AuthCookies.AUTH_PATH + "/me";

    @Override
    public String resolve(HttpServletRequest request) {
        if (isAuthEndpointThatDoesNotNeedToken(request.getRequestURI()) || request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (AuthCookies.ACCESS_TOKEN.equals(cookie.getName()) && !cookie.getValue().isBlank()) {
                return cookie.getValue();
            }
        }
        return null;
    }

    private boolean isAuthEndpointThatDoesNotNeedToken(String path) {
        return path.startsWith(AuthCookies.AUTH_PATH) && !path.equals(CURRENT_USER_PATH);
    }
}
