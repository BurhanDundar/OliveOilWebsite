package com.zeytinova.payment;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface PaymentRepository extends JpaRepository<Payment, UUID> {

    /** Sonuç işlenirken satır kilitlenir: callback ve mutabakat işi aynı ödemeyi iki kez işleyemez. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payment p where p.providerToken = :token")
    Optional<Payment> findForUpdateByProviderToken(@Param("token") String token);

    List<Payment> findAllByOrderIdOrderByCreatedAtDesc(UUID orderId);

    @Query("select p.providerToken from Payment p where p.status = 'INITIATED' and p.createdAt < :olderThan and p.createdAt > :newerThan")
    List<String> findStaleInitiatedTokens(@Param("olderThan") Instant olderThan, @Param("newerThan") Instant newerThan);
}
