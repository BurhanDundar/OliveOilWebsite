package com.zeytinova.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Yönetim uç noktalarında ikinci savunma hattı: yetkisi alınmış ya da hesabı kapatılmış bir yönetici,
 * token'ı süresi dolana kadar geçerli olsa bile içeri alınmaz.
 */
class AdminAccessInterceptor implements HandlerInterceptor {

    private final AdminAccountVerifier verifier;

    AdminAccessInterceptor(AdminAccountVerifier verifier) {
        this.verifier = verifier;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)
                || !verifier.isActiveAdmin(UUID.fromString(jwt.getSubject()))) {
            throw new AccessDeniedException("Yönetici yetkisi gerekli.");
        }
        return true;
    }
}
