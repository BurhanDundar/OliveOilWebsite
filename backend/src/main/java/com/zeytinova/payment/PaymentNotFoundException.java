package com.zeytinova.payment;

import com.zeytinova.common.error.ResourceNotFoundException;

public class PaymentNotFoundException extends ResourceNotFoundException {

    public PaymentNotFoundException() {
        super("Ödeme bulunamadı.");
    }
}
