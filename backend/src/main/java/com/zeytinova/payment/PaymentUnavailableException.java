package com.zeytinova.payment;

import com.zeytinova.common.error.ApiException;
import org.springframework.http.HttpStatus;

public class PaymentUnavailableException extends ApiException {

    public PaymentUnavailableException(String message) {
        super(HttpStatus.SERVICE_UNAVAILABLE, message);
    }
}
