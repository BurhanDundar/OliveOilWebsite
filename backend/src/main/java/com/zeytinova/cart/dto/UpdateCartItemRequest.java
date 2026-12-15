package com.zeytinova.cart.dto;

import com.zeytinova.cart.CartItem;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record UpdateCartItemRequest(
        @Min(value = CartItem.MIN_QUANTITY, message = "Adet en az 1 olmalıdır.")
        @Max(value = CartItem.MAX_QUANTITY, message = "Adet en fazla 99 olabilir.") int quantity) {
}
