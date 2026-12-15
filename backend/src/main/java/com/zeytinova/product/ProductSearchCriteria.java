package com.zeytinova.product;

import java.util.List;

/** Ürün listesi için isteğe bağlı filtreler; boş liste/null "filtre yok" demektir. */
public record ProductSearchCriteria(
        List<ProductCategory> categories,
        List<Volume> volumes,
        String query,
        ProductSort sort) {

    public ProductSearchCriteria {
        categories = categories == null ? List.of() : List.copyOf(categories);
        volumes = volumes == null ? List.of() : List.copyOf(volumes);
        query = query == null ? "" : query.strip();
        sort = sort == null ? ProductSort.RECOMMENDED : sort;
    }
}
