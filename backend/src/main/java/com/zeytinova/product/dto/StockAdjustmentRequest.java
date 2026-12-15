package com.zeytinova.product.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** delta pozitifse stok artar (ör. yeni mal girişi), negatifse azalır (ör. fire, sayım farkı). */
public record StockAdjustmentRequest(
        @NotNull(message = "Değişim miktarı zorunludur.") @Min(-1_000_000) @Max(1_000_000) Integer delta,
        @Size(max = 255, message = "Not en fazla 255 karakter olabilir.") String note) {
}
