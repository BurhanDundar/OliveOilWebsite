package com.zeytinova.order;

import com.zeytinova.cart.CartLine;
import com.zeytinova.cart.CartService;
import com.zeytinova.order.dto.OrderResponse;
import com.zeytinova.order.dto.ShippingAddressRequest;
import com.zeytinova.product.StockService;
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
    private final StockService stockService;
    private final OrderStatusChanger statusChanger;
    private final Clock clock;

    OrderService(OrderRepository orders, CartService cartService, StockService stockService,
                 OrderStatusChanger statusChanger, Clock clock) {
        this.statusChanger = statusChanger;
        this.orders = orders;
        this.cartService = cartService;
        this.stockService = stockService;
        this.clock = clock;
    }

    /** Sepeti siparişe çevirir ve sepeti boşaltır; ikisi tek transaction'da olur. */
    public OrderResponse placeOrder(UUID userId, ShippingAddressRequest address) {
        List<CartLine> lines = cartService.takeForCheckout(userId);
        if (lines.isEmpty()) {
            throw new EmptyCartException();
        }
        Order order = Order.place(userId, toAddress(address), lines, clock.instant());
        deductStock(order.getId(), lines);
        return OrderResponse.from(orders.save(order));
    }

    /**
     * Stok, ürün kimliğine göre sıralı düşülür: aynı ürünleri farklı sırayla içeren eşzamanlı siparişler
     * birbirini kilitleyip çıkmaza (deadlock) girmez. Biri yetersizse tüm transaction (sepet boşaltma dahil) geri alınır.
     */
    private void deductStock(UUID orderId, List<CartLine> lines) {
        lines.stream()
                .sorted(java.util.Comparator.comparing(line -> line.product().getId()))
                .forEach(line -> stockService.deductForOrder(line.product().getId(), line.quantity(), orderId));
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

    /** Müşteri yalnızca ödemesi henüz alınmamış kendi siparişini iptal edebilir; sonrası destek/yönetici işidir. */
    public OrderResponse cancelOwnOrder(UUID userId, UUID orderId) {
        Order order = orders.findForUpdate(orderId)
                .filter(found -> found.getUserId().equals(userId))
                .orElseThrow(OrderNotFoundException::new);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new InvalidOrderTransitionException(order.getStatus(), OrderStatus.CANCELLED);
        }
        statusChanger.apply(order, OrderStatus.CANCELLED, null, "Müşteri tarafından iptal edildi", userId);
        return OrderResponse.from(orders.findById(orderId).orElseThrow(OrderNotFoundException::new));
    }

    private ShippingAddress toAddress(ShippingAddressRequest request) {
        return new ShippingAddress(request.fullName(), request.phone(), request.city(), request.district(),
                request.addressLine(), request.postalCode());
    }
}
