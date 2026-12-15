package com.zeytinova.product.dto;

import com.zeytinova.product.Product;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Yönetim ekranının gördüğü tam ürün görünümü (stok, SKU, durum dahil). */
public record AdminProductResponse(
        UUID id,
        String slug,
        String sku,
        String name,
        String category,
        String volume,
        BigDecimal price,
        BigDecimal compareAtPrice,
        int discountPercent,
        String shortDescription,
        String description,
        List<String> highlights,
        boolean featured,
        String status,
        int stockQuantity,
        int lowStockThreshold,
        String stockState,
        List<ProductImageResponse> images,
        Instant createdAt,
        Instant updatedAt) {

    public static AdminProductResponse from(Product product) {
        return new AdminProductResponse(
                product.getId(), product.getSlug(), product.getSku(), product.getName(),
                product.getCategory().value(), product.getVolume().value(), product.getPrice(),
                product.getCompareAtPrice(), product.discountPercent(), product.getShortDescription(),
                product.getDescription(), product.getHighlights(), product.isFeatured(), product.getStatus().name(),
                product.getStockQuantity(), product.getLowStockThreshold(), product.stockState().name(),
                product.getImages().stream().map(ProductImageResponse::from).toList(),
                product.getCreatedAt(), product.getUpdatedAt());
    }
}
