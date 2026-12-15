package com.zeytinova.order;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Sipariş modülünün kullanıcı modülüne bağımlı olmaması için tersine çevrilmiş bağımlılık. */
public interface CustomerDirectory {

    record Customer(UUID id, String email, String fullName) {
    }

    Map<UUID, Customer> describe(Collection<UUID> userIds);

    /** E-posta veya ad soyadında geçen müşterilerin kimlikleri (en fazla {@code limit} adet). */
    Set<UUID> findIdsMatching(String query, int limit);
}
