package com.zeytinova.order;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface OrderRepository extends JpaRepository<Order, UUID>, JpaSpecificationExecutor<Order> {

    List<Order> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    @Query("select o.id from Order o where o.status = :status and o.createdAt < :createdBefore")
    List<UUID> findIdsByStatusAndCreatedAtBefore(@Param("status") OrderStatus status,
                                                 @Param("createdBefore") java.time.Instant createdBefore);

    /** Sahiplik sorguda zorunlu tutulur: başkasının siparişi "bulunamadı" gibi davranır. */
    Optional<Order> findByIdAndUserId(UUID id, UUID userId);

    /** Durum değişiminde satır kilitlenir: eşzamanlı iki iptal stoğu iki kez iade edemez. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findForUpdate(@Param("id") UUID id);
}
