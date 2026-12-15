package com.zeytinova.order;

import com.zeytinova.common.BusinessTime;
import com.zeytinova.common.persistence.LikePattern;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

final class AdminOrderSpecifications {

    private AdminOrderSpecifications() {
    }

    /** UUID, PostgreSQL'de lower() almaz; concat() değeri metne çevirir (UUID metni zaten küçük harftir). */
    private static Expression<String> idAsText(Root<Order> root, CriteriaBuilder builder) {
        return builder.function("concat", String.class, root.get("id"), builder.literal(""));
    }

    /**
     * @param query         sipariş no (kimliğin başı), teslimat adı/telefonu ya da müşteri (e-posta/ad) içinde arama
     * @param customerIds   {@code query}'ye uyan müşterilerin kimlikleri (müşteri adıyla aramak için)
     * @param from, to      mağaza saat diliminde, uçlar dahil gün aralığı
     */
    static Specification<Order> matching(String query, Set<UUID> customerIds, OrderStatus status, LocalDate from,
                                         LocalDate to, BigDecimal minTotal, BigDecimal maxTotal) {
        return (root, criteria, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (query != null && !query.isBlank()) {
                String pattern = LikePattern.contains(query.strip());
                List<Predicate> any = new ArrayList<>();
                any.add(builder.like(idAsText(root, builder), pattern, LikePattern.ESCAPE));
                any.add(builder.like(builder.lower(root.get("shippingAddress").get("fullName")), pattern, LikePattern.ESCAPE));
                any.add(builder.like(builder.lower(root.get("shippingAddress").get("phone")), pattern, LikePattern.ESCAPE));
                any.add(builder.like(builder.lower(root.get("trackingNumber")), pattern, LikePattern.ESCAPE));
                if (!customerIds.isEmpty()) {
                    any.add(root.get("userId").in(customerIds));
                }
                predicates.add(builder.or(any.toArray(Predicate[]::new)));
            }
            if (status != null) {
                predicates.add(builder.equal(root.get("status"), status));
            }
            if (from != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("createdAt"),
                        from.atStartOfDay(BusinessTime.ZONE).toInstant()));
            }
            if (to != null) {
                predicates.add(builder.lessThan(root.get("createdAt"),
                        to.plusDays(1).atStartOfDay(BusinessTime.ZONE).toInstant()));
            }
            if (minTotal != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("total"), minTotal));
            }
            if (maxTotal != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("total"), maxTotal));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
