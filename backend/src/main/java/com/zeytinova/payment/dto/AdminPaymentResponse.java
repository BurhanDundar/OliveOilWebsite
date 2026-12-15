package com.zeytinova.payment.dto;

import com.zeytinova.payment.Payment;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AdminPaymentResponse(
        UUID id, String provider, BigDecimal amount, String status, String failureReason, Instant createdAt,
        Instant completedAt) {

    public static AdminPaymentResponse from(Payment payment) {
        return new AdminPaymentResponse(payment.getId(), payment.getProvider(), payment.getAmount(),
                payment.getStatus().name(), payment.getFailureReason(), payment.getCreatedAt(), payment.getCompletedAt());
    }
}
