package com.zeytinova.product;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

    Optional<Product> findBySlugAndStatus(String slug, ProductStatus status);

    boolean existsBySlug(String slug);

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, UUID id);

    /**
     * Stoğu tek SQL'de, yeterliyse düşer: eşzamanlı iki sipariş son ürünü birlikte alamaz.
     * Yalnızca satıştaki (ACTIVE) ürünlerde çalışır. Etkilenen satır 0 ise düşüm yapılmamıştır.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Product p set p.stockQuantity = p.stockQuantity - :quantity, p.updatedAt = :now
            where p.id = :id and p.status = com.zeytinova.product.ProductStatus.ACTIVE
              and p.stockQuantity >= :quantity
            """)
    int deductForSale(@Param("id") UUID id, @Param("quantity") int quantity, @Param("now") Instant now);

    /** Stoğu delta kadar değiştirir; sonuç negatif olacaksa hiçbir şey yapmaz (0 döner). */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Product p set p.stockQuantity = p.stockQuantity + :delta, p.updatedAt = :now
            where p.id = :id and p.stockQuantity + :delta >= 0
            """)
    int changeStock(@Param("id") UUID id, @Param("delta") int delta, @Param("now") Instant now);

    @Query("select p.stockQuantity from Product p where p.id = :id")
    int findStockQuantity(@Param("id") UUID id);
}
