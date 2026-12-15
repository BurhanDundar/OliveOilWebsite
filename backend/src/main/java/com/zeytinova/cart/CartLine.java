package com.zeytinova.cart;

import com.zeytinova.product.Product;
import java.math.BigDecimal;

/** Sepetteki bir satır: ürünün güncel bilgisi ve adet. Tutarlar her zaman sunucuda hesaplanır. */
public record CartLine(Product product, int quantity) {

    public BigDecimal lineTotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
