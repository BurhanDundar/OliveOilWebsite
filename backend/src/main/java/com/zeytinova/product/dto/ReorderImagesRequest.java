package com.zeytinova.product.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/** Görsellerin yeni sırası; ilk görsel ürünün ana görselidir. */
public record ReorderImagesRequest(@NotEmpty @Size(max = 8) List<UUID> imageIds) {
}
