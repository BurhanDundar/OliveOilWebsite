package com.zeytinova.payment;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Ödeme sağlayıcısı soyutlaması. Uygulama yalnızca bu arayüzü bilir; iyzico gibi bir sağlayıcı
 * (ya da yerel test sağlayıcısı) arkasında değiştirilebilir.
 */
public interface PaymentProvider {

    record Line(UUID productId, String name, BigDecimal lineTotal) {
    }

    record Buyer(UUID id, String fullName, String email, String phone, String address, String city, String ip) {
    }

    record PaymentRequest(UUID orderId, BigDecimal amount, String callbackUrl, Buyer buyer, List<Line> lines) {
    }

    /** Sağlayıcıdaki ödeme oturumu: müşteri {@code redirectUrl}'e yönlendirilir, {@code token} sonucu sorgulamak içindir. */
    record PaymentSession(String token, String redirectUrl) {
    }

    enum Result { SUCCESS, FAILED, PENDING }

    record PaymentOutcome(Result result, BigDecimal paidAmount, String reason) {
        static PaymentOutcome success(BigDecimal paidAmount) {
            return new PaymentOutcome(Result.SUCCESS, paidAmount, null);
        }

        static PaymentOutcome failed(String reason) {
            return new PaymentOutcome(Result.FAILED, null, reason);
        }

        static PaymentOutcome pending() {
            return new PaymentOutcome(Result.PENDING, null, null);
        }
    }

    String name();

    /** Ödeme oturumu açar. Sağlayıcıya ulaşılamazsa {@link PaymentUnavailableException}. */
    PaymentSession start(PaymentRequest request);

    /**
     * Sonucu sağlayıcıdan KENDİSİNDEN sorgular. Tarayıcıdan gelen hiçbir değere güvenilmez.
     * Geçici bir hatada {@link PaymentVerificationException} fırlatır (ödeme beklemede kalır, sonra yeniden denenir).
     */
    PaymentOutcome verify(String token);
}
