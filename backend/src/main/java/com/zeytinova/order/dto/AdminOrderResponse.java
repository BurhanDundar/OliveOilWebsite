package com.zeytinova.order.dto;

import com.zeytinova.order.CustomerDirectory.Customer;
import com.zeytinova.order.Order;
import com.zeytinova.order.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

public record AdminOrderResponse(
        UUID id,
        String code,
        String status,
        List<String> allowedNextStatuses,
        BigDecimal total,
        Customer customer,
        ShippingAddressRequest shippingAddress,
        List<OrderItemResponse> items,
        String trackingNumber,
        String adminNote,
        List<StatusHistoryResponse> history,
        Instant createdAt,
        Instant updatedAt) {

    public static AdminOrderResponse from(Order order, Customer customer, Function<UUID, String> actorEmail) {
        var address = order.getShippingAddress();
        return new AdminOrderResponse(
                order.getId(),
                AdminOrderSummaryResponse.codeOf(order.getId()),
                order.getStatus().name(),
                // PAID yalnızca ödeme sağlayıcısı üzerinden otomatik geçilir; yöneticiye seçenek olarak sunulmaz.
                order.getStatus().allowedNext().stream().filter(next -> next != OrderStatus.PAID).map(Enum::name).sorted().toList(),
                order.getTotal(),
                customer,
                new ShippingAddressRequest(address.getFullName(), address.getPhone(), address.getCity(),
                        address.getDistrict(), address.getAddressLine(), address.getPostalCode()),
                order.getItems().stream().map(OrderItemResponse::from).toList(),
                order.getTrackingNumber(),
                order.getAdminNote(),
                order.getHistory().stream()
                        .map(entry -> StatusHistoryResponse.from(entry, actorEmail.apply(entry.getActorId()))).toList(),
                order.getCreatedAt(),
                order.getUpdatedAt());
    }
}
