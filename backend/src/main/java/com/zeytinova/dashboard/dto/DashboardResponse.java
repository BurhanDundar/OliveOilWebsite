package com.zeytinova.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Yönetim paneli özeti. Gelir: ödemesi alınmış ve iptal edilmemiş siparişlerin toplamı. */
public record DashboardResponse(
        int days,
        Period period,
        Today today,
        Map<String, Long> ordersByStatus,
        Catalog catalog,
        List<DailySales> dailySales,
        List<TopProduct> topProducts,
        List<LowStockProduct> lowStock) {

    public record Period(BigDecimal revenue, long orders, BigDecimal averageOrderValue) {
    }

    public record Today(BigDecimal revenue, long orders) {
    }

    public record Catalog(long activeProducts, long draftProducts, long outOfStockProducts, long customers) {
    }

    public record DailySales(LocalDate date, long orders, BigDecimal revenue) {
    }

    public record TopProduct(UUID productId, String name, long quantity, BigDecimal revenue) {
    }

    public record LowStockProduct(UUID productId, String name, String sku, int stockQuantity, int lowStockThreshold) {
    }
}
