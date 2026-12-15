package com.zeytinova.cart;

import com.zeytinova.common.error.ResourceNotFoundException;

public class CartItemNotFoundException extends ResourceNotFoundException {

    public CartItemNotFoundException() {
        super("Ürün sepetinizde bulunamadı.");
    }
}
