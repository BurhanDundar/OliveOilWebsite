package com.zeytinova.product;

import com.zeytinova.common.persistence.ValueEnumConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
class ProductCategoryConverter extends ValueEnumConverter<ProductCategory> {

    ProductCategoryConverter() {
        super(ProductCategory.class);
    }
}
