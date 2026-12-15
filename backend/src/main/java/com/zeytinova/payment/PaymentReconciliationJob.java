package com.zeytinova.payment;

import java.time.Clock;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Müşteri ödeme sonrası siteye dönemezse (tarayıcı kapandı, callback ulaşmadı) sonuç kaybolmasın diye,
 * sonuçlanmamış ödemeleri sağlayıcıdan yeniden sorgular. Çok eski denemeler (sağlayıcı oturumu zaten bitmiştir) atlanır.
 */
@Component
class PaymentReconciliationJob {

    private static final Logger log = LoggerFactory.getLogger(PaymentReconciliationJob.class);
    private static final Duration MIN_AGE = Duration.ofMinutes(5);
    private static final Duration MAX_AGE = Duration.ofHours(24);

    private final PaymentService payments;
    private final Clock clock;

    PaymentReconciliationJob(PaymentService payments, Clock clock) {
        this.payments = payments;
        this.clock = clock;
    }

    @Scheduled(cron = "${app.payment.reconcile-cron:0 */5 * * * *}")
    int reconcile() {
        var now = clock.instant();
        int resolved = 0;
        for (String token : payments.findStaleTokens(now.minus(MIN_AGE), now.minus(MAX_AGE))) {
            try {
                if (!"INITIATED".equals(payments.complete(token).status())) {
                    resolved++;
                }
            } catch (RuntimeException e) {
                log.warn("Ödeme mutabakatı başarısız (sonra yeniden denenecek): {}", e.getMessage());
            }
        }
        if (resolved > 0) {
            log.info("{} bekleyen ödeme sonuçlandırıldı", resolved);
        }
        return resolved;
    }
}
