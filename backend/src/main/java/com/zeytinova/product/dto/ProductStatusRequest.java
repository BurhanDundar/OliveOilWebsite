package com.zeytinova.product.dto;

import com.zeytinova.product.ProductStatus;
import jakarta.validation.constraints.NotNull;

public record ProductStatusRequest(@NotNull(message = "Durum zorunludur.") ProductStatus status) {
}
