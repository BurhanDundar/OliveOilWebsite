package com.zeytinova.order.dto;

import com.zeytinova.order.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderStatusChangeRequest(
        @NotNull OrderStatus status,
        @Size(max = 60) String trackingNumber,
        @Size(max = 500) String note) {
}
