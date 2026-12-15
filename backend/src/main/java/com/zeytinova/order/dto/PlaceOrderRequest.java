package com.zeytinova.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record PlaceOrderRequest(
        @NotNull(message = "Teslimat adresi zorunludur.") @Valid ShippingAddressRequest shippingAddress) {
}
