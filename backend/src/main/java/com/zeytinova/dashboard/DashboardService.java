package com.zeytinova.dashboard;

import com.zeytinova.common.BusinessTime;
import com.zeytinova.dashboard.dto.DashboardResponse;
import com.zeytinova.dashboard.dto.DashboardResponse.Catalog;
import com.zeytinova.dashboard.dto.DashboardResponse.DailySales;
import com.zeytinova.dashboard.dto.DashboardResponse.LowStockProduct;
import com.zeytinova.dashboard.dto.DashboardResponse.Period;
import com.zeytinova.dashboard.dto.DashboardResponse.Today;
import com.zeytinova.dashboard.dto.DashboardResponse.TopProduct;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Salt okunur raporlama sorguları. Birçok tabloyu birleştirdiği için entity/repository yerine doğrudan SQL kullanır;
 * böylece diğer modüllerin iç yapısına bağlanmaz.
 */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final int MIN_DAYS = 1;
    private static final int MAX_DAYS = 90;
    private static final int LIST_LIMIT = 5;
    private static final String REVENUE_STATUSES = "('PAID','PREPARING','SHIPPED','DELIVERED')";

    private final JdbcClient jdbc;
    private final Clock clock;

    DashboardService(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    public DashboardResponse summary(int requestedDays) {
        int days = Math.min(Math.max(requestedDays, MIN_DAYS), MAX_DAYS);
        LocalDate today = LocalDate.now(clock.withZone(BusinessTime.ZONE));
        LocalDate firstDay = today.minusDays(days - 1L);
        Instant since = firstDay.atStartOfDay(BusinessTime.ZONE).toInstant();

        List<DailySales> daily = dailySales(firstDay, today, since);
        BigDecimal revenue = daily.stream().map(DailySales::revenue).reduce(BigDecimal.ZERO, BigDecimal::add);
        long orders = daily.stream().mapToLong(DailySales::orders).sum();
        DailySales todaySales = daily.get(daily.size() - 1);

        return new DashboardResponse(
                days,
                new Period(revenue, orders, orders == 0 ? BigDecimal.ZERO
                        : revenue.divide(BigDecimal.valueOf(orders), 2, RoundingMode.HALF_UP)),
                new Today(todaySales.revenue(), todaySales.orders()),
                ordersByStatus(),
                catalog(),
                daily,
                topProducts(since),
                lowStock());
    }

    /** Eksik günler 0 ile doldurulur; grafik her zaman kesintisiz bir seri alır. */
    private List<DailySales> dailySales(LocalDate firstDay, LocalDate lastDay, Instant since) {
        Map<LocalDate, DailySales> found = new LinkedHashMap<>();
        jdbc.sql("""
                SELECT (created_at AT TIME ZONE :zone)::date AS day, COUNT(*) AS orders, COALESCE(SUM(total), 0) AS revenue
                FROM orders WHERE status IN %s AND created_at >= :since
                GROUP BY day""".formatted(REVENUE_STATUSES))
                .param("zone", BusinessTime.ZONE.getId()).param("since", java.sql.Timestamp.from(since))
                .query((rs, n) -> new DailySales(rs.getObject("day", LocalDate.class), rs.getLong("orders"),
                        rs.getBigDecimal("revenue")))
                .list().forEach(row -> found.put(row.date(), row));

        List<DailySales> series = new ArrayList<>();
        for (LocalDate day = firstDay; !day.isAfter(lastDay); day = day.plusDays(1)) {
            series.add(found.getOrDefault(day, new DailySales(day, 0, BigDecimal.ZERO)));
        }
        return series;
    }

    private Map<String, Long> ordersByStatus() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String status : List.of("PENDING_PAYMENT", "PAID", "PREPARING", "SHIPPED", "DELIVERED", "CANCELLED")) {
            counts.put(status, 0L);
        }
        jdbc.sql("SELECT status, COUNT(*) AS n FROM orders GROUP BY status")
                .query((rs, i) -> Map.entry(rs.getString("status"), rs.getLong("n")))
                .list().forEach(entry -> counts.put(entry.getKey(), entry.getValue()));
        return counts;
    }

    private Catalog catalog() {
        return jdbc.sql("""
                SELECT
                  (SELECT COUNT(*) FROM products WHERE status = 'ACTIVE')                          AS active_products,
                  (SELECT COUNT(*) FROM products WHERE status = 'DRAFT')                           AS draft_products,
                  (SELECT COUNT(*) FROM products WHERE status = 'ACTIVE' AND stock_quantity <= 0)  AS out_of_stock,
                  (SELECT COUNT(*) FROM users WHERE role = 'USER')                                 AS customers""")
                .query((rs, i) -> new Catalog(rs.getLong("active_products"), rs.getLong("draft_products"),
                        rs.getLong("out_of_stock"), rs.getLong("customers")))
                .single();
    }

    private List<TopProduct> topProducts(Instant since) {
        return jdbc.sql("""
                SELECT i.product_id, i.product_name, SUM(i.quantity) AS quantity, SUM(i.quantity * i.unit_price) AS revenue
                FROM order_items i JOIN orders o ON o.id = i.order_id
                WHERE o.status IN %s AND o.created_at >= :since
                GROUP BY i.product_id, i.product_name
                ORDER BY quantity DESC, revenue DESC
                LIMIT :limit""".formatted(REVENUE_STATUSES))
                .param("since", java.sql.Timestamp.from(since)).param("limit", LIST_LIMIT)
                .query((rs, n) -> new TopProduct(rs.getObject("product_id", UUID.class), rs.getString("product_name"),
                        rs.getLong("quantity"), rs.getBigDecimal("revenue")))
                .list();
    }

    /** Satıştaki ürünlerden stoğu eşiğin altına inenler, en azdan başlayarak. */
    private List<LowStockProduct> lowStock() {
        return jdbc.sql("""
                SELECT id, name, sku, stock_quantity, low_stock_threshold FROM products
                WHERE status = 'ACTIVE' AND stock_quantity <= low_stock_threshold
                ORDER BY stock_quantity ASC, name ASC LIMIT :limit""")
                .param("limit", 10)
                .query((rs, n) -> new LowStockProduct(rs.getObject("id", UUID.class), rs.getString("name"),
                        rs.getString("sku"), rs.getInt("stock_quantity"), rs.getInt("low_stock_threshold")))
                .list();
    }
}
