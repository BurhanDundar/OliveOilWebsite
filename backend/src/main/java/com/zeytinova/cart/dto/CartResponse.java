package com.zeytinova.cart.dto;

import com.zeytinova.cart.CartLine;
import java.math.BigDecimal;
import java.util.List;

public record CartResponse(List<CartItemResponse> items, int itemCount, BigDecimal subtotal) {

    public static CartResponse from(List<CartLine> lines) {
        return new CartResponse(
                lines.stream().map(CartItemResponse::from).toList(),
                lines.stream().mapToInt(CartLine::quantity).sum(),
                lines.stream().map(CartLine::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add));
    }
}
