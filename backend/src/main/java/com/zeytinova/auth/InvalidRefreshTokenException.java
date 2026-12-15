package com.zeytinova.auth;

import com.zeytinova.common.error.UnauthorizedException;

public class InvalidRefreshTokenException extends UnauthorizedException {

    public InvalidRefreshTokenException() {
        super("Oturum süresi doldu. Lütfen tekrar giriş yapın.");
    }
}
