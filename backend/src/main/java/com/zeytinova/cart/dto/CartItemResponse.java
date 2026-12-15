package com.zeytinova.cart.dto;

import com.zeytinova.cart.CartLine;
import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
        UUID productId,
        String slug,
        String name,
        String volume,
        String image,
        String imageAlt,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal) {

    public static CartItemResponse from(CartLine line) {
        return new CartItemResponse(
                line.product().getId(),
                line.product().getSlug(),
                line.product().getName(),
                line.product().getVolume().value(),
                line.product().getImagePath(),
                line.product().getImageAlt(),
                line.product().getPrice(),
                line.quantity(),
                line.lineTotal());
    }
}
