package com.zeytinova.product;

import com.zeytinova.common.ValueEnum;
import org.springframework.data.domain.Sort;

public enum ProductSort implements ValueEnum {
    RECOMMENDED("recommended", Sort.by(Sort.Order.desc("featured"), Sort.Order.asc("name"))),
    PRICE_ASC("price-asc", Sort.by("price")),
    PRICE_DESC("price-desc", Sort.by(Sort.Order.desc("price"))),
    NEWEST("newest", Sort.by(Sort.Order.desc("createdAt")));

    private final String value;
    private final Sort sort;

    ProductSort(String value, Sort sort) {
        this.value = value;
        this.sort = sort;
    }

    @Override
    public String value() {
        return value;
    }

    /** Aynı değerli kayıtlarda sıra değişmesin diye id ile tamamlanır. */
    public Sort toSort() {
        return sort.and(Sort.by("id"));
    }
}
