package com.zeytinova.order;

import com.zeytinova.common.error.ResourceNotFoundException;

public class OrderNotFoundException extends ResourceNotFoundException {

    public OrderNotFoundException() {
        super("Sipariş bulunamadı.");
    }
}
