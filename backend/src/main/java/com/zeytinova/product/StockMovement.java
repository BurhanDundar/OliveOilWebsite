package com.zeytinova.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Stok değişiminin değişmez kaydı (yalnızca eklenir). */
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private int delta;

    @Column(name = "stock_after", nullable = false)
    private int stockAfter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StockReason reason;

    private String note;

    @Column(name = "actor_id")
    private UUID actorId;

    @Column(name = "order_id")
    private UUID orderId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected StockMovement() {
        // JPA için
    }

    StockMovement(UUID productId, int delta, int stockAfter, StockReason reason, String note, UUID actorId,
                  UUID orderId, Instant now) {
        this.id = UUID.randomUUID();
        this.productId = productId;
        this.delta = delta;
        this.stockAfter = stockAfter;
        this.reason = reason;
        this.note = note;
        this.actorId = actorId;
        this.orderId = orderId;
        this.createdAt = now;
    }

    public UUID getId() { return id; }
    public int getDelta() { return delta; }
    public int getStockAfter() { return stockAfter; }
    public StockReason getReason() { return reason; }
    public String getNote() { return note; }
    public UUID getActorId() { return actorId; }
    public UUID getOrderId() { return orderId; }
    public Instant getCreatedAt() { return createdAt; }
}
