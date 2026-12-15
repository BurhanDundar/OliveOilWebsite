package com.zeytinova.product;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/** {@link ProductSearchCriteria} içindeki dolu filtreleri tek bir sorguya çevirir. */
final class ProductSpecifications {

    private static final char LIKE_ESCAPE = '\\';

    private ProductSpecifications() {
    }

    static Specification<Product> from(ProductSearchCriteria criteria) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (!criteria.categories().isEmpty()) {
                predicates.add(root.get("category").in(criteria.categories()));
            }
            if (!criteria.volumes().isEmpty()) {
                predicates.add(root.get("volume").in(criteria.volumes()));
            }
            if (!criteria.query().isEmpty()) {
                String pattern = "%" + escapeLike(criteria.query().toLowerCase()) + "%";
                predicates.add(builder.like(builder.lower(root.get("name")), pattern, LIKE_ESCAPE));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    /** Kullanıcı girdisindeki % ve _ karakterleri joker olarak yorumlanmasın. */
    private static String escapeLike(String input) {
        return input
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
