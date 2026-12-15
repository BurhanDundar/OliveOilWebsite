package com.zeytinova.product;

import com.zeytinova.common.error.BadRequestException;
import java.math.BigDecimal;
import java.util.List;

/** Ürünün düzenlenebilir tanımı; oluşturma ve güncellemede ortak kullanılır. */
public record ProductDetails(
        String name,
        String sku,
        ProductCategory category,
        Volume volume,
        BigDecimal price,
        BigDecimal compareAtPrice,
        String shortDescription,
        String description,
        List<String> highlights,
        boolean featured,
        int lowStockThreshold) {

    public ProductDetails {
        if (compareAtPrice != null && compareAtPrice.compareTo(price) <= 0) {
            throw new BadRequestException("Eski fiyat, güncel fiyattan yüksek olmalıdır.");
        }
        highlights = List.copyOf(highlights);
    }
}
