package com.zeytinova.payment;

import com.zeytinova.payment.dto.AdminPaymentResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/orders/{orderId}/payments")
class AdminPaymentController {

    private final PaymentService paymentService;

    AdminPaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    List<AdminPaymentResponse> list(@PathVariable UUID orderId) {
        return paymentService.paymentsOf(orderId).stream().map(AdminPaymentResponse::from).toList();
    }
}
