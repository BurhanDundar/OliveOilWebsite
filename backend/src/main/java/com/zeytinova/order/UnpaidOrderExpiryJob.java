package com.zeytinova.order;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Süresi içinde ödenmeyen siparişleri iptal eder ve stoğu serbest bırakır; terk edilmiş siparişler stoğu sonsuza dek tutmaz.
 * Her sipariş kendi transaction'ında işlenir; biri hata verse diğerleri etkilenmez.
 */
@Component
class UnpaidOrderExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(UnpaidOrderExpiryJob.class);

    private final OrderPayments orderPayments;
    private final Clock clock;
    private final Duration expiry;

    UnpaidOrderExpiryJob(OrderPayments orderPayments, Clock clock,
                         @Value("${app.orders.unpaid-expiry:PT24H}") Duration expiry) {
        this.orderPayments = orderPayments;
        this.clock = clock;
        this.expiry = expiry;
    }

    @Scheduled(cron = "${app.orders.expiry-cron:0 */15 * * * *}")
    int cancelExpired() {
        var cutoff = clock.instant().minus(expiry);
        List<UUID> expired = orderPayments.findExpiredUnpaid(cutoff);
        int cancelled = 0;
        for (UUID orderId : expired) {
            try {
                if (orderPayments.cancelIfStillUnpaid(orderId, cutoff)) {
                    cancelled++;
                }
            } catch (RuntimeException e) {
                log.error("Süresi dolan sipariş iptal edilemedi: {}", orderId, e);
            }
        }
        if (cancelled > 0) {
            log.info("Ödenmeyen {} sipariş iptal edildi, stok iade edildi", cancelled);
        }
        return cancelled;
    }
}
