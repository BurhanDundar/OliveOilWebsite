package com.zeytinova.payment;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Yalnızca yerel geliştirme ve testler içindir: gerçek para almaz. Müşteri, frontend'deki "test ödeme" sayfasında
 * sonucu kendisi seçer. Sonuç yine {@link #verify} üzerinden okunur; böylece uygulama akışı gerçek sağlayıcıyla aynıdır.
 * Durum bellektedir (tek instance, yeniden başlatmada kaybolur).
 */
class FakePaymentProvider implements PaymentProvider {

    private record Session(BigDecimal amount, Boolean success) {
    }

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final String frontendUrl;

    FakePaymentProvider(String frontendUrl) {
        this.frontendUrl = frontendUrl;
    }

    @Override
    public String name() {
        return "fake";
    }

    @Override
    public PaymentSession start(PaymentRequest request) {
        byte[] bytes = new byte[24];
        random.nextBytes(bytes);
        String token = "fake_" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(token, new Session(request.amount(), null));
        return new PaymentSession(token, frontendUrl + "/odeme/test?token=" + token);
    }

    /** Test ödeme sayfasındaki seçimi kaydeder. Bilinmeyen token için false döner. */
    boolean recordChoice(String token, boolean success) {
        return sessions.computeIfPresent(token, (key, session) -> new Session(session.amount(), success)) != null;
    }

    @Override
    public PaymentOutcome verify(String token) {
        Session session = sessions.get(token);
        if (session == null || session.success() == null) {
            return PaymentOutcome.pending();
        }
        return session.success() ? PaymentOutcome.success(session.amount()) : PaymentOutcome.failed("Ödeme reddedildi (test).");
    }
}
