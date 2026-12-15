package com.zeytinova.payment;

import com.zeytinova.payment.dto.PaymentResultResponse;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ödeme sağlayıcısının müşterinin tarayıcısını POST ile geri gönderdiği adres. Dışarıdan (başka bir alan adından)
 * geldiği için oturum çerezi ve CSRF belirteci taşımaz; bu yüzden SecurityConfig'te bu yol için CSRF/CORS atlanır.
 *
 * <p>Güvenlik buna dayanmaz: gelen değere güvenilmez, yalnızca {@code token} alınır ve sonuç sağlayıcıdan
 * sunucu tarafında sorgulanır. Bilinmeyen token hiçbir şeyi değiştirmez.
 */
@RestController
@RequestMapping("/api/v1/payments/callback")
class PaymentCallbackController {

    private static final Logger log = LoggerFactory.getLogger(PaymentCallbackController.class);

    private final PaymentService paymentService;
    private final PaymentProperties properties;

    PaymentCallbackController(PaymentService paymentService, PaymentProperties properties) {
        this.paymentService = paymentService;
        this.properties = properties;
    }

    @PostMapping
    ResponseEntity<Void> callback(@RequestParam("token") String token) {
        String base = properties.frontendUrl().replaceAll("/+$", "");
        String target;
        try {
            PaymentResultResponse result = paymentService.complete(token);
            target = "%s/siparisler/%s?odeme=%s".formatted(base, result.orderId(), outcomeOf(result.status()));
        } catch (PaymentNotFoundException e) {
            target = base + "/hesabim";
        } catch (RuntimeException e) {
            log.warn("Ödeme callback'i işlenemedi: {}", e.getMessage());
            target = base + "/hesabim?odeme=hata";
        }
        // 303: tarayıcı sonuç sayfasını GET ile açar (POST tekrarı olmaz).
        return ResponseEntity.status(303).header(HttpHeaders.LOCATION, URI.create(target).toString()).build();
    }

    private static String outcomeOf(String status) {
        return switch (PaymentStatus.valueOf(status)) {
            case SUCCEEDED -> "basarili";
            case FAILED -> "basarisiz";
            case REVIEW_REQUIRED -> "inceleme";
            case INITIATED -> "bekliyor";
        };
    }
}
