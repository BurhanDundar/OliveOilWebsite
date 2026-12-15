package com.zeytinova.order;

import com.zeytinova.common.api.PageResponse;
import com.zeytinova.common.api.Paging;
import com.zeytinova.order.dto.AdminOrderResponse;
import com.zeytinova.order.dto.AdminOrderSummaryResponse;
import com.zeytinova.order.dto.OrderNoteRequest;
import com.zeytinova.order.dto.OrderStatusChangeRequest;
import com.zeytinova.security.CurrentUserId;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Yönetim sipariş API'si. Yetkilendirme {@code /api/v1/admin/**} kuralı ve AdminAccessInterceptor ile sağlanır. */
@RestController
@RequestMapping("/api/v1/admin/orders")
class AdminOrderController {

    private final AdminOrderService orderService;

    AdminOrderController(AdminOrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    PageResponse<AdminOrderSummaryResponse> list(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) BigDecimal minTotal,
            @RequestParam(required = false) BigDecimal maxTotal,
            @RequestParam(required = false) AdminOrderSort sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + Paging.DEFAULT_SIZE) int size) {
        return orderService.search(query, status, from, to, minTotal, maxTotal, sort, page, size);
    }

    @GetMapping("/{id}")
    AdminOrderResponse get(@PathVariable UUID id) {
        return orderService.get(id);
    }

    @PatchMapping("/{id}/status")
    AdminOrderResponse changeStatus(@CurrentUserId UUID actorId, @PathVariable UUID id,
                                    @Valid @RequestBody OrderStatusChangeRequest request) {
        return orderService.changeStatus(actorId, id, request);
    }

    @PutMapping("/{id}/note")
    AdminOrderResponse updateNote(@CurrentUserId UUID actorId, @PathVariable UUID id,
                                  @Valid @RequestBody OrderNoteRequest request) {
        return orderService.updateNote(actorId, id, request);
    }
}
