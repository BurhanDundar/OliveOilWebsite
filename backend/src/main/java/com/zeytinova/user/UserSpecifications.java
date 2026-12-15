package com.zeytinova.user;

import com.zeytinova.common.persistence.LikePattern;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

final class UserSpecifications {

    private UserSpecifications() {
    }

    /** Boş/null filtreler yok sayılır; arama e-posta ve ad soyad içinde yapılır. */
    static Specification<User> matching(String query, Role role, Boolean enabled) {
        return (root, criteria, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (query != null && !query.isBlank()) {
                String pattern = LikePattern.contains(query.strip());
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("email")), pattern, LikePattern.ESCAPE),
                        builder.like(builder.lower(root.get("fullName")), pattern, LikePattern.ESCAPE)));
            }
            if (role != null) {
                predicates.add(builder.equal(root.get("role"), role));
            }
            if (enabled != null) {
                predicates.add(builder.equal(root.get("enabled"), enabled));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
