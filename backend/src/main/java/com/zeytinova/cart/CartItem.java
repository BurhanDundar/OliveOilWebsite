package com.zeytinova.cart;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Kullanıcının sepetindeki bir ürün satırı. Yazma işlemleri {@link CartItemRepository} üzerinden atomik yapılır. */
@Entity
@Table(name = "cart_items")
public class CartItem {

    public static final int MIN_QUANTITY = 1;
    public static final int MAX_QUANTITY = 99;

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "added_at", nullable = false)
    private Instant addedAt;

    protected CartItem() {
        // JPA için
    }

    public UUID getProductId() { return productId; }
    public int getQuantity() { return quantity; }
}
