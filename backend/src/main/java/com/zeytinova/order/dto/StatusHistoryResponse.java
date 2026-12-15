package com.zeytinova.order.dto;

import com.zeytinova.order.OrderStatusHistory;
import java.time.Instant;

public record StatusHistoryResponse(String from, String to, String note, String actorEmail, Instant createdAt) {

    public static StatusHistoryResponse from(OrderStatusHistory entry, String actorEmail) {
        return new StatusHistoryResponse(entry.getFromStatus() == null ? null : entry.getFromStatus().name(),
                entry.getToStatus().name(), entry.getNote(), actorEmail, entry.getCreatedAt());
    }
}
