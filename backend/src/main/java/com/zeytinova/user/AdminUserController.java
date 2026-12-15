package com.zeytinova.user;

import com.zeytinova.common.api.PageResponse;
import com.zeytinova.common.api.Paging;
import com.zeytinova.security.CurrentUserId;
import com.zeytinova.user.dto.AdminUserResponse;
import com.zeytinova.user.dto.UpdateUserRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
class AdminUserController {

    private final AdminUserService adminUserService;

    AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    PageResponse<AdminUserResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + Paging.DEFAULT_SIZE) int size) {
        return adminUserService.search(q, role, enabled, page, size);
    }

    @PatchMapping("/{userId}")
    AdminUserResponse update(@CurrentUserId UUID actorId, @PathVariable UUID userId,
                             @Valid @RequestBody UpdateUserRequest request) {
        return adminUserService.update(actorId, userId, request);
    }
}
