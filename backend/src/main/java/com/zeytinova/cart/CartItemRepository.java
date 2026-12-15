package com.zeytinova.cart;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface CartItemRepository extends JpaRepository<CartItem, UUID> {

    List<CartItem> findAllByUserIdOrderByAddedAtAsc(UUID userId);

    @Query("select c.quantity from CartItem c where c.userId = :userId and c.productId = :productId")
    Optional<Integer> findQuantity(@Param("userId") UUID userId, @Param("productId") UUID productId);

    /** Satırları kilitler: aynı sepetle eşzamanlı iki sipariş denemesinden yalnızca biri başarılı olur. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CartItem c where c.userId = :userId order by c.addedAt")
    List<CartItem> findAllForUpdate(@Param("userId") UUID userId);

    /** Tek SQL'de ekle-ya-da-artır: eşzamanlı isteklerde bile benzersizlik ihlali oluşmaz. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            INSERT INTO cart_items (id, user_id, product_id, quantity, added_at)
            VALUES (:id, :userId, :productId, :quantity, :now)
            ON CONFLICT (user_id, product_id)
            DO UPDATE SET quantity = LEAST(CAST(:maxQuantity AS int), cart_items.quantity + EXCLUDED.quantity)
            """, nativeQuery = true)
    void addOrIncrease(@Param("id") UUID id, @Param("userId") UUID userId, @Param("productId") UUID productId,
                       @Param("quantity") int quantity, @Param("now") Instant now,
                       @Param("maxQuantity") int maxQuantity);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update CartItem c set c.quantity = :quantity where c.userId = :userId and c.productId = :productId")
    int updateQuantity(@Param("userId") UUID userId, @Param("productId") UUID productId,
                       @Param("quantity") int quantity);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from CartItem c where c.userId = :userId and c.productId = :productId")
    void deleteItem(@Param("userId") UUID userId, @Param("productId") UUID productId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from CartItem c where c.userId = :userId")
    void deleteAllByUser(@Param("userId") UUID userId);
}
