package com.zeytinova.order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    /** Sahiplik sorguda zorunlu tutulur: başkasının siparişi "bulunamadı" gibi davranır. */
    Optional<Order> findByIdAndUserId(UUID id, UUID userId);
}
