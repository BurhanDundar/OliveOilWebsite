package com.zeytinova.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateImageRequest(
        @NotBlank(message = "Alternatif metin zorunludur.") @Size(max = 255, message = "En fazla 255 karakter olabilir.") String alt) {
}
