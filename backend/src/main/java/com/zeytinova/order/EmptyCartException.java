package com.zeytinova.order;

import com.zeytinova.common.error.ApiException;
import org.springframework.http.HttpStatus;

public class EmptyCartException extends ApiException {

    public EmptyCartException() {
        super(HttpStatus.BAD_REQUEST, "Sepetiniz boş; sipariş oluşturulamaz.");
    }
}
