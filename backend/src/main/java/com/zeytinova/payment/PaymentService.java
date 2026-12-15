package com.zeytinova.payment;

import com.zeytinova.order.OrderPayments;
import com.zeytinova.order.OrderPayments.PayableOrder;
import com.zeytinova.payment.PaymentProvider.Buyer;
import com.zeytinova.payment.PaymentProvider.Line;
import com.zeytinova.payment.PaymentProvider.PaymentOutcome;
import com.zeytinova.payment.PaymentProvider.PaymentRequest;
import com.zeytinova.payment.PaymentProvider.PaymentSession;
import com.zeytinova.payment.dto.PaymentResultResponse;
import com.zeytinova.payment.dto.PaymentStartResponse;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository payments;
    private final PaymentProvider provider;
    private final PaymentProperties properties;
    private final OrderPayments orders;
    private final Clock clock;

    PaymentService(PaymentRepository payments, PaymentProvider provider, PaymentProperties properties,
                   OrderPayments orders, Clock clock) {
        this.payments = payments;
        this.provider = provider;
        this.properties = properties;
        this.orders = orders;
        this.clock = clock;
    }

    /** Sağlayıcıda ödeme oturumu açar; tutar daima sunucudaki sipariş tutarıdır (istemciden alınmaz). */
    public PaymentStartResponse start(UUID userId, UUID orderId, String clientIp) {
        PayableOrder order = orders.loadPayable(userId, orderId);
        List<Line> lines = order.lines().stream()
                .map(line -> new Line(line.productId(), line.name(), line.lineTotal())).toList();
        Buyer buyer = new Buyer(userId, order.customerName(), order.customerEmail(), order.phone(), order.address(),
                order.city(), clientIp);

        PaymentSession session = provider.start(new PaymentRequest(order.id(), order.total(), properties.callbackUrl(), buyer, lines));
        Payment payment = payments.save(Payment.initiate(order.id(), provider.name(), session.token(), order.total(), clock.instant()));
        return new PaymentStartResponse(payment.getId(), session.redirectUrl());
    }

    /**
     * Ödeme sonucunu sağlayıcıdan doğrulayıp uygular. Idempotenttir: sonuçlanmış ödeme tekrar işlenmez.
     * Sağlayıcı sorgusu satır kilidi altında yapılır; böylece callback ve mutabakat işi aynı ödemeyi iki kez uygulayamaz.
     */
    public PaymentResultResponse complete(String token) {
        Payment payment = payments.findForUpdateByProviderToken(token).orElseThrow(PaymentNotFoundException::new);
        if (payment.getStatus() == PaymentStatus.INITIATED) {
            apply(payment, provider.verify(token));
        }
        return new PaymentResultResponse(payment.getOrderId(), payment.getStatus().name());
    }

    private void apply(Payment payment, PaymentOutcome outcome) {
        switch (outcome.result()) {
            case PENDING -> { /* sonuç henüz yok; sonra tekrar sorgulanır */ }
            case FAILED -> payment.finish(PaymentStatus.FAILED, outcome.reason(), clock.instant());
            case SUCCESS -> applySuccess(payment, outcome);
        }
    }

    private void applySuccess(Payment payment, PaymentOutcome outcome) {
        BigDecimal paid = outcome.paidAmount();
        if (paid == null || paid.compareTo(payment.getAmount()) != 0) {
            log.error("Ödeme tutarı uyuşmuyor: payment={} beklenen={} ödenen={}", payment.getId(), payment.getAmount(), paid);
            payment.finish(PaymentStatus.REVIEW_REQUIRED, "Ödenen tutar sipariş tutarıyla uyuşmuyor.", clock.instant());
        } else if (orders.markPaid(payment.getOrderId(), provider.name())) {
            payment.finish(PaymentStatus.SUCCEEDED, null, clock.instant());
        } else {
            log.error("Ödeme alındı ama sipariş artık ödeme beklemiyor: payment={} order={}", payment.getId(), payment.getOrderId());
            payment.finish(PaymentStatus.REVIEW_REQUIRED, "Ödeme alındı ancak sipariş artık ödeme beklemiyor; iade gerekebilir.", clock.instant());
        }
    }

    /** Yönetim ekranı için bir siparişin ödeme denemeleri. */
    @Transactional(readOnly = true)
    public List<Payment> paymentsOf(UUID orderId) {
        return payments.findAllByOrderIdOrderByCreatedAtDesc(orderId);
    }

    /** Yalnızca token'ın sahibi (siparişi veren müşteri) için: test sağlayıcısındaki sonucu kaydedip uygular. */
    UUID ownerOfPaymentToken(String token) {
        Payment payment = payments.findForUpdateByProviderToken(token).orElseThrow(PaymentNotFoundException::new);
        return orders.ownerOf(payment.getOrderId());
    }

    List<String> findStaleTokens(java.time.Instant olderThan, java.time.Instant newerThan) {
        return payments.findStaleInitiatedTokens(olderThan, newerThan);
    }
}
