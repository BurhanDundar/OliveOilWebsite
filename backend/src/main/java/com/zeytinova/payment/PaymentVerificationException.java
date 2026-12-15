package com.zeytinova.payment;

import com.zeytinova.common.error.ApiException;
import org.springframework.http.HttpStatus;

/** Sağlayıcıdan sonuç alınamadı (geçici). Ödeme durumu değişmez; mutabakat işi yeniden dener. */
public class PaymentVerificationException extends ApiException {

    public PaymentVerificationException(String message) {
        super(HttpStatus.BAD_GATEWAY, message);
    }
}
