package com.zeytinova.auth;

import com.zeytinova.user.dto.UserResponse;

public record AuthResult(UserResponse user, AuthTokens tokens) {
}
