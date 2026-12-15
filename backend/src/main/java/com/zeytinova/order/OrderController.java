package com.zeytinova.order;

import com.zeytinova.order.dto.OrderResponse;
import com.zeytinova.order.dto.PlaceOrderRequest;
import com.zeytinova.security.CurrentUserId;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
class OrderController {

    private final OrderService orderService;

    OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** Siparişin içeriği istemciden alınmaz; sunucudaki sepetten oluşturulur. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    OrderResponse place(@CurrentUserId UUID userId, @Valid @RequestBody PlaceOrderRequest request) {
        return orderService.placeOrder(userId, request.shippingAddress());
    }

    @GetMapping
    List<OrderResponse> list(@CurrentUserId UUID userId) {
        return orderService.listOrders(userId);
    }

    @PostMapping("/{orderId}/cancel")
    OrderResponse cancel(@CurrentUserId UUID userId, @PathVariable UUID orderId) {
        return orderService.cancelOwnOrder(userId, orderId);
    }

    @GetMapping("/{orderId}")
    OrderResponse get(@CurrentUserId UUID userId, @PathVariable UUID orderId) {
        return orderService.getOrder(userId, orderId);
    }
}
