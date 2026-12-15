package com.zeytinova.order;

import com.zeytinova.common.ValueEnum;
import org.springframework.data.domain.Sort;

public enum AdminOrderSort implements ValueEnum {
    CREATED_DESC("created-desc", Sort.by(Sort.Order.desc("createdAt"))),
    CREATED_ASC("created-asc", Sort.by(Sort.Order.asc("createdAt"))),
    TOTAL_DESC("total-desc", Sort.by(Sort.Order.desc("total"))),
    TOTAL_ASC("total-asc", Sort.by(Sort.Order.asc("total")));

    private final String value;
    private final Sort sort;

    AdminOrderSort(String value, Sort sort) {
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
