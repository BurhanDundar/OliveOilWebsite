package com.zeytinova.product.dto;

import com.zeytinova.product.Product;
import com.zeytinova.product.ProductImage;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Mağazanın (herkese açık) gördüğü ürün görünümü. Tam stok sayısı ve dahili alanlar (SKU vb.) yer almaz. */
public record ProductResponse(
        UUID id,
        String slug,
        String name,
        String category,
        String volume,
        BigDecimal price,
        /** İndirim öncesi fiyat; indirim yoksa null. */
        BigDecimal oldPrice,
        int discountPercent,
        String image,
        String imageAlt,
        List<ProductImageResponse> images,
        String shortDescription,
        String description,
        List<String> highlights,
        boolean featured,
        boolean inStock,
        Instant createdAt) {

    public static ProductResponse from(Product product) {
        ProductImage primary = product.primaryImage().orElse(null);
        return new ProductResponse(
                product.getId(),
                product.getSlug(),
                product.getName(),
                product.getCategory().value(),
                product.getVolume().value(),
                product.getPrice(),
                product.getCompareAtPrice(),
                product.discountPercent(),
                primary == null ? "" : primary.getUrl(),
                primary == null ? "" : primary.getAltText(),
                product.getImages().stream().map(ProductImageResponse::from).toList(),
                product.getShortDescription(),
                product.getDescription(),
                product.getHighlights(),
                product.isFeatured(),
                product.isInStock(),
                product.getCreatedAt());
    }
}
