package com.zeytinova.order.dto;

import com.zeytinova.order.CustomerDirectory.Customer;
import com.zeytinova.order.Order;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AdminOrderSummaryResponse(
        UUID id, String code, String status, BigDecimal total, int itemCount, String customerEmail,
        String customerName, String shippingCity, String trackingNumber, Instant createdAt) {

    public static AdminOrderSummaryResponse from(Order order, Customer customer) {
        return new AdminOrderSummaryResponse(order.getId(), codeOf(order.getId()), order.getStatus().name(),
                order.getTotal(), order.getItems().stream().mapToInt(item -> item.getQuantity()).sum(),
                customer == null ? null : customer.email(), order.getShippingAddress().getFullName(),
                order.getShippingAddress().getCity(), order.getTrackingNumber(), order.getCreatedAt());
    }

    /** Müşteri ve destek ekibinin kolayca söyleyebileceği kısa sipariş no. */
    public static String codeOf(UUID id) {
        return id.toString().substring(0, 8).toUpperCase(java.util.Locale.ROOT);
    }
}
