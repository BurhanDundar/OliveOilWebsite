package com.zeytinova.payment.dto;

import java.util.UUID;

public record PaymentResultResponse(UUID orderId, String status) {
}
