package com.zeytinova.product;

import com.zeytinova.common.persistence.LikePattern;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/** {@link ProductSearchCriteria} içindeki dolu filtreleri tek bir sorguya çevirir; yalnızca yayındaki ürünler döner. */
final class ProductSpecifications {

    private ProductSpecifications() {
    }

    static Specification<Product> from(ProductSearchCriteria criteria) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(builder.equal(root.get("status"), ProductStatus.ACTIVE)); // mağazada yalnızca yayındakiler
            if (!criteria.categories().isEmpty()) {
                predicates.add(root.get("category").in(criteria.categories()));
            }
            if (!criteria.volumes().isEmpty()) {
                predicates.add(root.get("volume").in(criteria.volumes()));
            }
            if (!criteria.query().isEmpty()) {
                predicates.add(builder.like(builder.lower(root.get("name")), LikePattern.contains(criteria.query()),
                        LikePattern.ESCAPE));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
