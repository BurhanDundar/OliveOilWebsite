package com.zeytinova.product;

import com.zeytinova.common.ValueEnum;

public enum ProductCategory implements ValueEnum {
    NATUREL_SIZMA("naturel-sizma"),
    ORGANIK("organik"),
    ERKEN_HASAT("erken-hasat");

    private final String value;

    ProductCategory(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }
}
