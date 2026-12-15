package com.zeytinova.order.dto;

import com.zeytinova.order.Order;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String status,
        BigDecimal total,
        ShippingAddressRequest shippingAddress,
        List<OrderItemResponse> items,
        String trackingNumber,
        Instant createdAt) {

    public static OrderResponse from(Order order) {
        var address = order.getShippingAddress();
        return new OrderResponse(
                order.getId(),
                order.getStatus().name(),
                order.getTotal(),
                new ShippingAddressRequest(address.getFullName(), address.getPhone(), address.getCity(),
                        address.getDistrict(), address.getAddressLine(), address.getPostalCode()),
                order.getItems().stream().map(OrderItemResponse::from).toList(),
                order.getTrackingNumber(),
                order.getCreatedAt());
    }
}
