package com.zeytinova.common.error;

import org.springframework.http.HttpStatus;

/** HTTP durumu belli, istemciye güvenle gösterilebilir mesaj taşıyan uygulama hatalarının tabanı. */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
