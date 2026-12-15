package com.zeytinova.order;

import java.util.Set;

/**
 * Sipariş yaşam döngüsü. İzin verilen geçişler tek yerde (burada) tanımlıdır:
 * PENDING_PAYMENT → PAID → PREPARING → SHIPPED → DELIVERED; SHIPPED'dan önce her aşamada CANCELLED.
 */
public enum OrderStatus {
    PENDING_PAYMENT,
    PAID,
    PREPARING,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    public Set<OrderStatus> allowedNext() {
        return switch (this) {
            case PENDING_PAYMENT -> Set.of(PAID, CANCELLED);
            case PAID -> Set.of(PREPARING, CANCELLED);
            case PREPARING -> Set.of(SHIPPED, CANCELLED);
            case SHIPPED -> Set.of(DELIVERED);
            case DELIVERED, CANCELLED -> Set.of();
        };
    }

    public boolean canMoveTo(OrderStatus target) {
        return allowedNext().contains(target);
    }

    /** Gelir sayılan durumlar: ödemesi alınmış ve iptal edilmemiş siparişler. */
    public boolean countsAsRevenue() {
        return this == PAID || this == PREPARING || this == SHIPPED || this == DELIVERED;
    }
}
