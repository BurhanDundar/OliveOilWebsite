package com.zeytinova.common.error;

import org.springframework.http.HttpStatus;

/** İstemcinin gönderdiği değer iş kurallarına uymadığında; 400 olarak yanıtlanır. */
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
