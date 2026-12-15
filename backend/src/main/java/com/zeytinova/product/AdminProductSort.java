package com.zeytinova.product;

import com.zeytinova.common.ValueEnum;
import org.springframework.data.domain.Sort;

public enum AdminProductSort implements ValueEnum {
    UPDATED_DESC("updated-desc", Sort.by(Sort.Order.desc("updatedAt"))),
    CREATED_DESC("created-desc", Sort.by(Sort.Order.desc("createdAt"))),
    NAME_ASC("name-asc", Sort.by(Sort.Order.asc("name"))),
    PRICE_ASC("price-asc", Sort.by(Sort.Order.asc("price"))),
    PRICE_DESC("price-desc", Sort.by(Sort.Order.desc("price"))),
    STOCK_ASC("stock-asc", Sort.by(Sort.Order.asc("stockQuantity"))),
    STOCK_DESC("stock-desc", Sort.by(Sort.Order.desc("stockQuantity")));

    private final String value;
    private final Sort sort;

    AdminProductSort(String value, Sort sort) {
        this.value = value;
        this.sort = sort;
    }

    @Override
    public String value() {
        return value;
    }

    public Sort toSort() {
        return sort.and(Sort.by("id"));
    }
}
