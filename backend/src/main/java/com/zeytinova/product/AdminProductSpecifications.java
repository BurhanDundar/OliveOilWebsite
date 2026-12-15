package com.zeytinova.product;

import com.zeytinova.common.persistence.LikePattern;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/** Yönetim listesi filtreleri: arama ad, SKU ve slug içinde yapılır; boş filtreler yok sayılır. */
final class AdminProductSpecifications {

    private AdminProductSpecifications() {
    }

    static Specification<Product> matching(String query, ProductStatus status, ProductCategory category,
                                           StockFilter stock, Boolean featured) {
        return (root, criteria, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (query != null && !query.isBlank()) {
                String pattern = LikePattern.contains(query.strip());
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("name")), pattern, LikePattern.ESCAPE),
                        builder.like(builder.lower(root.get("sku")), pattern, LikePattern.ESCAPE),
                        builder.like(builder.lower(root.get("slug")), pattern, LikePattern.ESCAPE)));
            }
            if (status != null) {
                predicates.add(builder.equal(root.get("status"), status));
            }
            if (category != null) {
                predicates.add(builder.equal(root.get("category"), category));
            }
            if (featured != null) {
                predicates.add(builder.equal(root.get("featured"), featured));
            }
            if (stock == StockFilter.OUT) {
                predicates.add(builder.lessThanOrEqualTo(root.get("stockQuantity"), 0));
            } else if (stock == StockFilter.LOW) {
                predicates.add(builder.greaterThan(root.get("stockQuantity"), 0));
                predicates.add(builder.lessThanOrEqualTo(root.get("stockQuantity"), root.<Integer>get("lowStockThreshold")));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
