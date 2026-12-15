package com.zeytinova.product.dto;

import com.zeytinova.product.StockMovement;
import java.time.Instant;
import java.util.UUID;

public record StockMovementResponse(
        UUID id, int delta, int stockAfter, String reason, String note, String actorEmail, UUID orderId,
        Instant createdAt) {

    public static StockMovementResponse from(StockMovement movement, String actorEmail) {
        return new StockMovementResponse(movement.getId(), movement.getDelta(), movement.getStockAfter(),
                movement.getReason().name(), movement.getNote(), actorEmail, movement.getOrderId(),
                movement.getCreatedAt());
    }
}
