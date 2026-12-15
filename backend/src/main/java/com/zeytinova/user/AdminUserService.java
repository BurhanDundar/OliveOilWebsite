package com.zeytinova.user;

import com.zeytinova.audit.AuditAction;
import com.zeytinova.audit.AuditService;
import com.zeytinova.common.api.PageResponse;
import com.zeytinova.common.api.Paging;
import com.zeytinova.common.error.ConflictException;
import com.zeytinova.user.dto.AdminUserResponse;
import com.zeytinova.user.dto.UpdateUserRequest;
import java.time.Clock;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AdminUserService {

    private static final String ENTITY_TYPE = "USER";

    private final UserRepository users;
    private final AuditService audit;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    AdminUserService(UserRepository users, AuditService audit, ApplicationEventPublisher events, Clock clock) {
        this.users = users;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> search(String query, Role role, Boolean enabled, int page, int size) {
        return PageResponse.of(
                users.findAll(UserSpecifications.matching(query, role, enabled),
                        Paging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))),
                user -> AdminUserResponse.from(user, clock));
    }

    /**
     * Yönetici kendi hesabını değiştiremez: kendini devre dışı bırakıp ya da yetkisini düşürüp sistemi
     * yöneticisiz bırakması engellenir. Bu kural, her zaman en az bir aktif yönetici kalmasını da garanti eder
     * (işlemi yapan yönetici hedeften farklı ve aktiftir).
     */
    public AdminUserResponse update(UUID actorId, UUID targetId, UpdateUserRequest request) {
        if (actorId.equals(targetId)) {
            throw new ConflictException("Kendi hesabınızı bu ekrandan değiştiremezsiniz.");
        }
        User target = users.findById(targetId).orElseThrow(UserNotFoundException::new);

        if (request.role() != null && request.role() != target.getRole()) {
            String details = target.getRole() + " → " + request.role() + " (" + target.getEmail() + ")";
            target.changeRole(request.role());
            audit.record(actorId, AuditAction.USER_ROLE_CHANGED, ENTITY_TYPE, targetId.toString(), details);
        }
        if (request.enabled() != null && request.enabled() != target.isEnabled()) {
            applyEnabled(actorId, target, request.enabled());
        }
        return AdminUserResponse.from(target, clock);
    }

    private void applyEnabled(UUID actorId, User target, boolean enabled) {
        if (enabled) {
            target.enable();
            audit.record(actorId, AuditAction.USER_ENABLED, ENTITY_TYPE, target.getId().toString(), target.getEmail());
            return;
        }
        target.disable();
        events.publishEvent(new UserDeactivatedEvent(target.getId())); // oturumları kapatır
        audit.record(actorId, AuditAction.USER_DISABLED, ENTITY_TYPE, target.getId().toString(), target.getEmail());
    }
}
