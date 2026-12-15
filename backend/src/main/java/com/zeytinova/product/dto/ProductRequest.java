package com.zeytinova.product.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * Ürün oluşturma ve güncelleme isteği. `slug` ve `initialStock` yalnızca oluşturmada kullanılır
 * (slug sonradan değişmez; stok değişimi stok düzeltme ucundan yapılır). Boş bırakılan slug ve sku otomatik üretilir.
 */
public record ProductRequest(
        @NotBlank(message = "Ürün adı zorunludur.") @Size(max = 160, message = "Ürün adı en fazla 160 karakter olabilir.") String name,
        @Size(max = 120) @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$", message = "Slug yalnızca küçük harf, rakam ve tire içerebilir.") String slug,
        @Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9-]{2,39}$", message = "SKU 3-40 karakter olmalı; harf, rakam ve tire içerebilir.") String sku,
        @NotBlank(message = "Kategori zorunludur.") String category,
        @NotBlank(message = "Hacim zorunludur.") String volume,
        @NotNull(message = "Fiyat zorunludur.") @DecimalMin(value = "0.01", message = "Fiyat 0'dan büyük olmalıdır.")
        @Digits(integer = 8, fraction = 2, message = "Fiyat en fazla 2 ondalık basamak içerebilir.") BigDecimal price,
        @DecimalMin(value = "0.01", message = "Eski fiyat 0'dan büyük olmalıdır.")
        @Digits(integer = 8, fraction = 2, message = "Eski fiyat en fazla 2 ondalık basamak içerebilir.") BigDecimal compareAtPrice,
        @NotBlank(message = "Kısa açıklama zorunludur.") @Size(max = 500, message = "Kısa açıklama en fazla 500 karakter olabilir.") String shortDescription,
        @Size(max = 5000, message = "Açıklama en fazla 5000 karakter olabilir.") String description,
        @Size(max = 10, message = "En fazla 10 öne çıkan özellik girilebilir.") List<@NotBlank @Size(max = 120) String> highlights,
        Boolean featured,
        @Min(0) @Max(100_000) Integer lowStockThreshold,
        @Min(0) @Max(1_000_000) Integer initialStock) {

    @AssertTrue(message = "Eski fiyat, güncel fiyattan yüksek olmalıdır.")
    boolean isCompareAtPriceAbovePrice() {
        return compareAtPrice == null || price == null || compareAtPrice.compareTo(price) > 0;
    }
}
