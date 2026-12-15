package com.zeytinova.payment.dto;

import java.util.UUID;

/** Müşteri {@code redirectUrl}'e yönlendirilir (sağlayıcının ödeme sayfası). */
public record PaymentStartResponse(UUID paymentId, String redirectUrl) {
}
