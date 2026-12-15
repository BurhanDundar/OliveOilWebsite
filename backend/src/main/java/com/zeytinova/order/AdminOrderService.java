package com.zeytinova.order;

import com.zeytinova.audit.ActorDirectory;
import com.zeytinova.audit.AuditAction;
import com.zeytinova.audit.AuditService;
import com.zeytinova.common.api.PageResponse;
import com.zeytinova.common.error.BadRequestException;
import com.zeytinova.common.api.Paging;
import com.zeytinova.order.CustomerDirectory.Customer;
import com.zeytinova.order.dto.AdminOrderResponse;
import com.zeytinova.order.dto.AdminOrderSummaryResponse;
import com.zeytinova.order.dto.OrderNoteRequest;
import com.zeytinova.order.dto.OrderStatusChangeRequest;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AdminOrderService {

    static final String ENTITY_TYPE = "ORDER";
    private static final int CUSTOMER_SEARCH_LIMIT = 200;

    private final OrderRepository orders;
    private final CustomerDirectory customers;
    private final ActorDirectory actors;
    private final OrderStatusChanger statusChanger;
    private final AuditService audit;
    private final Clock clock;

    AdminOrderService(OrderRepository orders, CustomerDirectory customers, ActorDirectory actors,
                      OrderStatusChanger statusChanger, AuditService audit, Clock clock) {
        this.orders = orders;
        this.customers = customers;
        this.actors = actors;
        this.statusChanger = statusChanger;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminOrderSummaryResponse> search(String query, OrderStatus status, LocalDate from,
                                                          LocalDate to, BigDecimal minTotal, BigDecimal maxTotal,
                                                          AdminOrderSort sort, int page, int size) {
        Set<UUID> matchingCustomers = query == null || query.isBlank()
                ? Set.of() : customers.findIdsMatching(query.strip(), CUSTOMER_SEARCH_LIMIT);
        AdminOrderSort effectiveSort = sort == null ? AdminOrderSort.CREATED_DESC : sort;
        Page<Order> result = orders.findAll(
                AdminOrderSpecifications.matching(query, matchingCustomers, status, from, to, minTotal, maxTotal),
                Paging.of(page, size, effectiveSort.toSort()));
        Map<UUID, Customer> byId = customers.describe(result.getContent().stream().map(Order::getUserId).distinct().toList());
        return PageResponse.of(result, order -> AdminOrderSummaryResponse.from(order, byId.get(order.getUserId())));
    }

    @Transactional(readOnly = true)
    public AdminOrderResponse get(UUID id) {
        return toDetail(orders.findById(id).orElseThrow(OrderNotFoundException::new));
    }

    public AdminOrderResponse changeStatus(UUID actorId, UUID id, OrderStatusChangeRequest request) {
        if (request.status() == OrderStatus.PAID) {
            throw new BadRequestException("Ödeme, ödeme sağlayıcısı üzerinden otomatik alınır; elle \"ödeme alındı\" yapılamaz.");
        }
        Order order = orders.findForUpdate(id).orElseThrow(OrderNotFoundException::new);
        OrderStatus before = order.getStatus();
        statusChanger.apply(order, request.status(), request.trackingNumber(), blankToNull(request.note()), actorId);
        audit.record(actorId, AuditAction.ORDER_STATUS_CHANGED, ENTITY_TYPE, id.toString(),
                "%s → %s".formatted(before, request.status()));
        return toDetail(orders.findById(id).orElseThrow(OrderNotFoundException::new)); // iade sonrası taze okuma
    }

    public AdminOrderResponse updateNote(UUID actorId, UUID id, OrderNoteRequest request) {
        Order order = orders.findForUpdate(id).orElseThrow(OrderNotFoundException::new);
        order.changeAdminNote(request.adminNote(), clock.instant());
        audit.record(actorId, AuditAction.ORDER_NOTE_UPDATED, ENTITY_TYPE, id.toString(), null);
        return toDetail(order);
    }

    private AdminOrderResponse toDetail(Order order) {
        Customer customer = customers.describe(Set.of(order.getUserId())).get(order.getUserId());
        return AdminOrderResponse.from(order, customer, actors::emailOf);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
