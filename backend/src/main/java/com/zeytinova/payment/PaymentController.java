package com.zeytinova.payment;

import com.zeytinova.payment.dto.PaymentStartResponse;
import com.zeytinova.security.CurrentUserId;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders/{orderId}/payments")
class PaymentController {

    private final PaymentService paymentService;

    PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /** Müşterinin kendi siparişi için ödeme başlatır; yanıttaki adrese yönlendirilir. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    PaymentStartResponse start(@CurrentUserId UUID userId, @PathVariable UUID orderId, HttpServletRequest request) {
        return paymentService.start(userId, orderId, request.getRemoteAddr());
    }
}
