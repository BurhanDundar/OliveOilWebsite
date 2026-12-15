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
        BigDecimal lineTotal,
        /** Şu an alınabilecek en fazla adet (stok); ürün satıştan kalktıysa 0. */
        int availableQuantity,
        /** Satışta mı ve seçilen adet stokta var mı? false ise sipariş verilemez. */
        boolean available) {

    public static CartItemResponse from(CartLine line) {
        return new CartItemResponse(
                line.product().getId(),
                line.product().getSlug(),
                line.product().getName(),
                line.product().getVolume().value(),
                line.product().primaryImage().map(image -> image.getUrl()).orElse(""),
                line.product().primaryImage().map(image -> image.getAltText()).orElse(""),
                line.product().getPrice(),
                line.quantity(),
                line.lineTotal(),
                line.product().isActive() ? line.product().getStockQuantity() : 0,
                line.product().isActive() && line.product().getStockQuantity() >= line.quantity());
    }
}
