package com.zeytinova.audit;

import com.zeytinova.audit.dto.AuditLogResponse;
import com.zeytinova.common.api.PageResponse;
import com.zeytinova.common.api.Paging;
import jakarta.persistence.criteria.Predicate;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuditService {

    private final AuditLogRepository logs;
    private final ActorDirectory actors;
    private final Clock clock;

    AuditService(AuditLogRepository logs, ActorDirectory actors, Clock clock) {
        this.logs = logs;
        this.actors = actors;
        this.clock = clock;
    }

    /** Yönetici işlemini, işlemi yapanla birlikte kaydeder. İşlemle aynı transaction'da çalışır. */
    public void record(UUID actorId, AuditAction action, String entityType, String entityId, String details) {
        logs.save(new AuditLog(actorId, actors.emailOf(actorId), action, entityType, entityId, details,
                clock.instant()));
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponse> search(AuditAction action, String entityType, int page, int size) {
        Specification<AuditLog> filter = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (action != null) {
                predicates.add(builder.equal(root.get("action"), action));
            }
            if (entityType != null && !entityType.isBlank()) {
                predicates.add(builder.equal(root.get("entityType"), entityType.strip()));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
        return PageResponse.of(
                logs.findAll(filter, Paging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))),
                AuditLogResponse::from);
    }
}
