package com.zeytinova.product.dto;

import com.zeytinova.product.Product;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** API'nin dışarı verdiği ürün görünümü; entity doğrudan sızdırılmaz. */
public record ProductResponse(
        UUID id,
        String slug,
        String name,
        String category,
        String volume,
        BigDecimal price,
        String image,
        String imageAlt,
        String shortDescription,
        List<String> highlights,
        boolean featured,
        Instant createdAt) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSlug(),
                product.getName(),
                product.getCategory().value(),
                product.getVolume().value(),
                product.getPrice(),
                product.getImagePath(),
                product.getImageAlt(),
                product.getShortDescription(),
                List.copyOf(product.getHighlights()),
                product.isFeatured(),
                product.getCreatedAt());
    }
}
