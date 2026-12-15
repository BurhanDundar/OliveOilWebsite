package com.zeytinova.product;

import com.zeytinova.common.ValueEnum;

public enum Volume implements ValueEnum {
    ML_500("500 ml"),
    ML_750("750 ml"),
    LITER_1("1 L"),
    LITER_5("5 L");

    private final String value;

    Volume(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }
}
