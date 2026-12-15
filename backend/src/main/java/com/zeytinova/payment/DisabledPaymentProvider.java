package com.zeytinova.payment;

/** Ödeme yapılandırılmamışsa kullanılır; uygulama açılır ama ödeme başlatılamaz. */
class DisabledPaymentProvider implements PaymentProvider {

    @Override
    public String name() {
        return "none";
    }

    @Override
    public PaymentSession start(PaymentRequest request) {
        throw new PaymentUnavailableException("Ödeme şu an alınamıyor. Lütfen daha sonra tekrar deneyin.");
    }

    @Override
    public PaymentOutcome verify(String token) {
        throw new PaymentUnavailableException("Ödeme şu an alınamıyor.");
    }
}
