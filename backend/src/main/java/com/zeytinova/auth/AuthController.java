package com.zeytinova.auth;

import com.zeytinova.auth.dto.LoginRequest;
import com.zeytinova.auth.dto.RegisterRequest;
import com.zeytinova.security.AuthCookies;
import com.zeytinova.security.CurrentUserId;
import com.zeytinova.user.dto.UserResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
class AuthController {

    private final AuthService authService;
    private final AuthCookies cookies;

    AuthController(AuthService authService, AuthCookies cookies) {
        this.authService = authService;
        this.cookies = cookies;
    }

    @PostMapping("/register")
    ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return withSessionCookies(HttpStatus.CREATED, authService.register(request));
    }

    @PostMapping("/login")
    ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        return withSessionCookies(HttpStatus.OK, authService.login(request));
    }

    @PostMapping("/refresh")
    ResponseEntity<UserResponse> refresh(
            @CookieValue(name = AuthCookies.REFRESH_TOKEN, required = false) String refreshToken) {
        return withSessionCookies(HttpStatus.OK, authService.refresh(refreshToken));
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(@CookieValue(name = AuthCookies.REFRESH_TOKEN, required = false) String refreshToken) {
        authService.logout(refreshToken);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookies.clearAccess().toString())
                .header(HttpHeaders.SET_COOKIE, cookies.clearRefresh().toString())
                .build();
    }

    @GetMapping("/me")
    UserResponse me(@CurrentUserId UUID userId) {
        return authService.currentUser(userId);
    }

    private ResponseEntity<UserResponse> withSessionCookies(HttpStatus status, AuthResult result) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookies.access(result.tokens().accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE, cookies.refresh(result.tokens().refreshToken()).toString())
                .body(result.user());
    }
}
