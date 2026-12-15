package com.zeytinova.product.dto;

import com.zeytinova.product.ProductImage;
import java.util.UUID;

public record ProductImageResponse(UUID id, String url, String alt, int position) {

    public static ProductImageResponse from(ProductImage image) {
        return new ProductImageResponse(image.getId(), image.getUrl(), image.getAltText(), image.getPosition());
    }
}
