package com.zeytinova.common.error;

import org.springframework.http.HttpStatus;

/** Kimlik doğrulaması başarısız olduğunda; 401 olarak yanıtlanır. */
public class UnauthorizedException extends ApiException {

    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}
