package com.zeytinova.product;

import com.zeytinova.common.error.ResourceNotFoundException;

public class ProductNotFoundException extends ResourceNotFoundException {

    public ProductNotFoundException(String slug) {
        super("Ürün bulunamadı: " + slug);
    }
}
