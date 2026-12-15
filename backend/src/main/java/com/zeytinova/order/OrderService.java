package com.zeytinova.order;

import com.zeytinova.cart.CartLine;
import com.zeytinova.cart.CartService;
import com.zeytinova.order.dto.OrderResponse;
import com.zeytinova.order.dto.ShippingAddressRequest;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orders;
    private final CartService cartService;
    private final Clock clock;

    OrderService(OrderRepository orders, CartService cartService, Clock clock) {
        this.orders = orders;
        this.cartService = cartService;
        this.clock = clock;
    }

    /** Sepeti siparişe çevirir ve sepeti boşaltır; ikisi tek transaction'da olur. */
    public OrderResponse placeOrder(UUID userId, ShippingAddressRequest address) {
        List<CartLine> lines = cartService.takeForCheckout(userId);
        if (lines.isEmpty()) {
            throw new EmptyCartException();
        }
        Order order = Order.place(userId, toAddress(address), lines, clock.instant());
        return OrderResponse.from(orders.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders(UUID userId) {
        return orders.findAllByUserIdOrderByCreatedAtDesc(userId).stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID userId, UUID orderId) {
        return orders.findByIdAndUserId(orderId, userId)
                .map(OrderResponse::from)
                .orElseThrow(OrderNotFoundException::new);
    }

    private ShippingAddress toAddress(ShippingAddressRequest request) {
        return new ShippingAddress(request.fullName(), request.phone(), request.city(), request.district(),
                request.addressLine(), request.postalCode());
    }
}
