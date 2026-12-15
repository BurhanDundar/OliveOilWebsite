package com.zeytinova.product;

import com.zeytinova.common.error.ConflictException;
import java.time.Clock;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Stok değişiminin tek giriş noktası. Her değişim atomik yapılır ve {@link StockMovement} olarak kaydedilir.
 * Sipariş akışında çağıranın transaction'ına katılır: sipariş başarısız olursa stok düşümü de geri alınır.
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class StockService {

    private final ProductRepository products;
    private final StockMovementRepository movements;
    private final Clock clock;

    StockService(ProductRepository products, StockMovementRepository movements, Clock clock) {
        this.products = products;
        this.movements = movements;
        this.clock = clock;
    }

    /** Satış için stok düşer; yetersizse ya da ürün satışta değilse {@link InsufficientStockException}. */
    public void deductForOrder(UUID productId, int quantity, UUID orderId) {
        if (products.deductForSale(productId, quantity, clock.instant()) == 0) {
            Product product = products.findById(productId).orElseThrow(() -> new ProductNotFoundException(productId.toString()));
            throw product.isActive()
                    ? new InsufficientStockException(product.getName(), product.getStockQuantity())
                    : new InsufficientStockException(product.getName());
        }
        record(productId, -quantity, StockReason.ORDER_PLACED, null, null, orderId);
    }

    /** Yeni ürüne başlangıç stoğu verir (ürün kaydedildikten sonra çağrılır). */
    public void initialize(UUID actorId, UUID productId, int quantity) {
        if (quantity > 0) {
            changeAndRecord(productId, quantity, StockReason.INITIAL, "Başlangıç stoğu", actorId, null);
        }
    }

    /** İptal edilen siparişin stoğunu iade eder. */
    public void restoreForOrder(UUID productId, int quantity, UUID orderId) {
        changeAndRecord(productId, quantity, StockReason.ORDER_CANCELLED, null, null, orderId);
    }

    /** Yönetici düzeltmesi; sonuç negatif olamaz. Yeni stok miktarını döner. */
    public int adjust(UUID actorId, UUID productId, int delta, String note) {
        if (delta == 0) {
            throw new ConflictException("Stok değişimi sıfır olamaz.");
        }
        return changeAndRecord(productId, delta, StockReason.ADMIN_ADJUSTMENT, note, actorId, null);
    }

    private int changeAndRecord(UUID productId, int delta, StockReason reason, String note, UUID actorId,
                                UUID orderId) {
        if (products.changeStock(productId, delta, clock.instant()) == 0) {
            Product product = products.findById(productId).orElseThrow(() -> new ProductNotFoundException(productId.toString()));
            throw new ConflictException("Stok negatif olamaz (mevcut: %d).".formatted(product.getStockQuantity()));
        }
        return record(productId, delta, reason, note, actorId, orderId);
    }

    private int record(UUID productId, int delta, StockReason reason, String note, UUID actorId, UUID orderId) {
        int stockAfter = products.findStockQuantity(productId);
        movements.save(new StockMovement(productId, delta, stockAfter, reason, note, actorId, orderId, clock.instant()));
        return stockAfter;
    }
}
