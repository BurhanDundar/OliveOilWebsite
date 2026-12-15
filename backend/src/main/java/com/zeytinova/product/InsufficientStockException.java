package com.zeytinova.product;

import com.zeytinova.common.error.ConflictException;

public class InsufficientStockException extends ConflictException {

    public InsufficientStockException(String productName, int available) {
        super("%s için yeterli stok yok (kalan: %d).".formatted(productName, available));
    }

    /** Ürün satıştan kaldırılmış ya da yayında değil. */
    public InsufficientStockException(String productName) {
        super("%s şu anda satışta değil.".formatted(productName));
    }
}
