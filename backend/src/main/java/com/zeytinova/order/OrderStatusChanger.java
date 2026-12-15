package com.zeytinova.order;

import com.zeytinova.product.StockService;
import java.time.Clock;
import java.util.Comparator;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Durum değişiminin tek uygulama noktası (yönetici ve müşteri iptali aynı kuralları kullanır).
 * İptalde stok iade edilir; ürünler kimliğe göre sıralı işlenir (kilit sırası sabit, deadlock yok).
 */
@Component
class OrderStatusChanger {

    private final StockService stockService;
    private final Clock clock;

    OrderStatusChanger(StockService stockService, Clock clock) {
        this.stockService = stockService;
        this.clock = clock;
    }

    /**
     * Not: stok iadesi persistence context'i temizler; bu yüzden durum değişimi iadeden ÖNCE yapılır ve
     * çağıran, sonucu göstermek için siparişi yeniden yüklemelidir.
     */
    void apply(Order lockedOrder, OrderStatus target, String tracking, String note, UUID actorId) {
        lockedOrder.changeStatus(target, tracking, note, actorId, clock.instant());
        if (target == OrderStatus.CANCELLED) {
            UUID orderId = lockedOrder.getId();
            lockedOrder.getItems().stream()
                    .sorted(Comparator.comparing(OrderItem::getProductId))
                    .forEach(item -> stockService.restoreForOrder(item.getProductId(), item.getQuantity(), orderId));
        }
    }
}
