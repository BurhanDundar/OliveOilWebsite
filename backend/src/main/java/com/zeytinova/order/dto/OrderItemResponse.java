package com.zeytinova.order.dto;

import com.zeytinova.order.OrderItem;
import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID productId, String productName, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {

    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
                item.getProductId(), item.getProductName(), item.getUnitPrice(), item.getQuantity(),
                item.lineTotal());
    }
}
