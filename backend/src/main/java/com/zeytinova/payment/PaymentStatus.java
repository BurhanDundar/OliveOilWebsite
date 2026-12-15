package com.zeytinova.payment;

public enum PaymentStatus {
    /** Başlatıldı, sonuç bekleniyor. */
    INITIATED,
    SUCCEEDED,
    FAILED,
    /** Sağlayıcı ödemeyi aldı ama sipariş artık ödeme beklemiyor ya da tutar uyuşmuyor: elle inceleme/iade gerekir. */
    REVIEW_REQUIRED
}
