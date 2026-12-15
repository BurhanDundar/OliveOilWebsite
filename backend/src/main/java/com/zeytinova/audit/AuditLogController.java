package com.zeytinova.audit;

import com.zeytinova.audit.dto.AuditLogResponse;
import com.zeytinova.common.api.PageResponse;
import com.zeytinova.common.api.Paging;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/audit-logs")
class AuditLogController {

    private final AuditService auditService;

    AuditLogController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    PageResponse<AuditLogResponse> list(
            @RequestParam(required = false) AuditAction action,
            @RequestParam(required = false) String entityType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + Paging.DEFAULT_SIZE) int size) {
        return auditService.search(action, entityType, page, size);
    }
}
