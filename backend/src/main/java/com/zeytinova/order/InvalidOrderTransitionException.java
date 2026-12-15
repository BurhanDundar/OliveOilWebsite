package com.zeytinova.order;

import com.zeytinova.common.error.ConflictException;

public class InvalidOrderTransitionException extends ConflictException {

    public InvalidOrderTransitionException(OrderStatus from, OrderStatus to) {
        super("Sipariş %s durumundan %s durumuna geçirilemez.".formatted(from, to));
    }
}
