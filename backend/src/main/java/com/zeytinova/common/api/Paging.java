package com.zeytinova.common.api;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

/** İstemciden gelen sayfa parametrelerini güvenli sınırlara çeker (çok büyük sayfa istenemez). */
public final class Paging {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    private Paging() {
    }

    public static PageRequest of(int page, int size, Sort sort) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_SIZE), sort);
    }
}
