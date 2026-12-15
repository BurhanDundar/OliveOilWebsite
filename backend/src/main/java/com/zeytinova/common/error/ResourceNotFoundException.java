package com.zeytinova.common.error;

import org.springframework.http.HttpStatus;

/** İstenen kaynak bulunamadığında fırlatılır; 404 olarak yanıtlanır. */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
