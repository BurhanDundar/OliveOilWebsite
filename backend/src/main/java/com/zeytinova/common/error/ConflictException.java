package com.zeytinova.common.error;

import org.springframework.http.HttpStatus;

/** Mevcut durumla çakışan istekler (ör. zaten kayıtlı e-posta); 409 olarak yanıtlanır. */
public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
