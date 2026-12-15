package com.zeytinova.payment;

import com.zeytinova.payment.dto.FakeChoiceRequest;
import com.zeytinova.payment.dto.PaymentResultResponse;
import com.zeytinova.security.CurrentUserId;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Yalnızca {@code PAYMENT_PROVIDER=fake} iken var olan test ödeme ucu. Diğer sağlayıcılarda hiç kaydedilmez (404). */
@RestController
@RequestMapping("/api/v1/payments/fake")
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "app.payment.provider", havingValue = "fake")
class FakePaymentController {

    private final PaymentService paymentService;
    private final PaymentProvider provider;

    FakePaymentController(PaymentService paymentService, PaymentProvider provider) {
        this.paymentService = paymentService;
        this.provider = provider;
    }

    @PostMapping("/{token}/complete")
    PaymentResultResponse complete(@CurrentUserId UUID userId, @PathVariable String token,
                                   @Valid @RequestBody FakeChoiceRequest request) {
        if (!paymentService.ownerOfPaymentToken(token).equals(userId)) {
            throw new PaymentNotFoundException(); // başkasının ödemesi "yok" gibi davranır
        }
        ((FakePaymentProvider) provider).recordChoice(token, request.success());
        return paymentService.complete(token);
    }
}
