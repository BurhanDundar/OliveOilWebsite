package com.zeytinova.order;

import com.zeytinova.cart.CartLine;
import com.zeytinova.common.error.BadRequestException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false)
    private BigDecimal total;

    @Embedded
    private ShippingAddress shippingAddress;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "tracking_number")
    private String trackingNumber;

    @Column(name = "admin_note")
    private String adminNote;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    @OrderBy("createdAt ASC")
    @BatchSize(size = 50)
    private List<OrderStatusHistory> history = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("productName ASC")
    @BatchSize(size = 50)
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {
        // JPA için
    }

    /** Sepet satırlarından sipariş oluşturur; toplam tutar burada, sunucudaki fiyatlarla hesaplanır. */
    static Order place(UUID userId, ShippingAddress shippingAddress, List<CartLine> lines, Instant now) {
        Order order = new Order();
        order.id = UUID.randomUUID();
        order.userId = userId;
        order.status = OrderStatus.PENDING_PAYMENT;
        order.shippingAddress = shippingAddress;
        order.createdAt = now;
        order.updatedAt = now;
        order.history.add(new OrderStatusHistory(order, null, OrderStatus.PENDING_PAYMENT, "Sipariş oluşturuldu", userId, now));
        lines.forEach(line -> order.items.add(OrderItem.snapshotOf(line, order)));
        order.total = order.items.stream().map(OrderItem::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return order;
    }

    /** Geçişin geçerliliğini kontrol eder, durumu değiştirir ve geçmişe yazar. Stok iadesi çağıranın sorumluluğudur. */
    void changeStatus(OrderStatus target, String tracking, String note, UUID actorId, Instant now) {
        if (!status.canMoveTo(target)) {
            throw new InvalidOrderTransitionException(status, target);
        }
        if (target == OrderStatus.SHIPPED) {
            if (tracking == null || tracking.isBlank()) {
                throw new BadRequestException("Kargoya verilen sipariş için takip numarası zorunludur.");
            }
            trackingNumber = tracking.strip();
        }
        history.add(new OrderStatusHistory(this, status, target, note, actorId, now));
        status = target;
        updatedAt = now;
    }

    void changeAdminNote(String note, Instant now) {
        adminNote = note == null || note.isBlank() ? null : note.strip();
        updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public Instant getUpdatedAt() { return updatedAt; }
    public String getTrackingNumber() { return trackingNumber; }
    public String getAdminNote() { return adminNote; }
    public List<OrderStatusHistory> getHistory() { return List.copyOf(history); }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public ShippingAddress getShippingAddress() { return shippingAddress; }
    public Instant getCreatedAt() { return createdAt; }
    public List<OrderItem> getItems() { return List.copyOf(items); }
}
