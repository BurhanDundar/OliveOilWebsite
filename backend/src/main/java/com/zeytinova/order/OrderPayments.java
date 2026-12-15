package com.zeytinova.order;

import com.zeytinova.common.error.ConflictException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sipariş modülünün ödeme modülüne açtığı dar arayüz. Ödeme modülü siparişin iç yapısını bilmez;
 * sipariş modülü de ödemeyi bilmez (bağımlılık tek yönlüdür: payment → order).
 */
@Service
@Transactional
public class OrderPayments {

    public record PayableLine(UUID productId, String name, BigDecimal lineTotal) {
    }

    public record PayableOrder(
            UUID id, UUID userId, BigDecimal total, String customerName, String customerEmail, String phone,
            String address, String city, List<PayableLine> lines) {
    }

    private static final String PAID_NOTE = "Ödeme alındı";
    static final String EXPIRED_NOTE = "Ödeme süresi doldu; otomatik iptal edildi";

    private final OrderRepository orders;
    private final CustomerDirectory customers;
    private final OrderStatusChanger statusChanger;
    private final Clock clock;

    OrderPayments(OrderRepository orders, CustomerDirectory customers, OrderStatusChanger statusChanger, Clock clock) {
        this.orders = orders;
        this.customers = customers;
        this.statusChanger = statusChanger;
        this.clock = clock;
    }

    /** Müşterinin kendi, hâlâ ödeme bekleyen siparişi; aksi halde 404 / 409. */
    @Transactional(readOnly = true)
    public PayableOrder loadPayable(UUID userId, UUID orderId) {
        Order order = orders.findByIdAndUserId(orderId, userId).orElseThrow(OrderNotFoundException::new);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ConflictException("Bu sipariş ödeme beklemiyor.");
        }
        CustomerDirectory.Customer customer = customers.describe(List.of(userId)).get(userId);
        var address = order.getShippingAddress();
        return new PayableOrder(
                order.getId(), userId, order.getTotal(),
                address.getFullName(), customer == null ? "" : customer.email(), address.getPhone(),
                "%s, %s".formatted(address.getAddressLine(), address.getDistrict()), address.getCity(),
                order.getItems().stream()
                        .map(item -> new PayableLine(item.getProductId(), item.getProductName(), item.lineTotal()))
                        .toList());
    }

    @Transactional(readOnly = true)
    public UUID ownerOf(UUID orderId) {
        return orders.findById(orderId).map(Order::getUserId).orElseThrow(OrderNotFoundException::new);
    }

    /** Siparişi "ödendi" yapar. Sipariş artık ödeme beklemiyorsa (iptal edilmiş, zaten ödenmiş) false döner. */
    public boolean markPaid(UUID orderId, String providerName) {
        Optional<Order> locked = orders.findForUpdate(orderId);
        if (locked.isEmpty() || locked.get().getStatus() != OrderStatus.PENDING_PAYMENT) {
            return false;
        }
        Order order = locked.get();
        statusChanger.apply(order, OrderStatus.PAID, null, "%s (%s)".formatted(PAID_NOTE, providerName), order.getUserId());
        return true;
    }

    /** Süresi dolan ödenmemiş siparişlerin kimlikleri. */
    @Transactional(readOnly = true)
    public List<UUID> findExpiredUnpaid(Instant createdBefore) {
        return orders.findIdsByStatusAndCreatedAtBefore(OrderStatus.PENDING_PAYMENT, createdBefore);
    }

    /** Hâlâ ödenmemişse iptal eder ve stoğu iade eder. İptal edildiyse true. */
    public boolean cancelIfStillUnpaid(UUID orderId, Instant createdBefore) {
        Optional<Order> locked = orders.findForUpdate(orderId);
        if (locked.isEmpty()) {
            return false;
        }
        Order order = locked.get();
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT || !order.getCreatedAt().isBefore(createdBefore)) {
            return false;
        }
        statusChanger.apply(order, OrderStatus.CANCELLED, null, EXPIRED_NOTE, order.getUserId());
        return true;
    }
}
