package com.zeytinova.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.zeytinova.TestcontainersConfiguration;
import com.zeytinova.support.TestPayments;
import com.zeytinova.support.TestUsers;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, TestUsers.class, TestPayments.class})
class UnpaidOrderExpiryIntegrationTest {

    private static final String PRODUCT_ID = "7815a5a7-e713-5eac-824a-515ef5fea0f6"; // Organik 5 L
    private static final String ADDRESS = """
            {"shippingAddress":{"fullName":"Şerife Türksever","phone":"0532 123 45 67","city":"İzmir",
            "district":"Urla","addressLine":"Zeytin Sokak No: 5 Daire: 2","postalCode":"35430"}}""";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TestUsers users;
    @Autowired
    private TestPayments payments;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private UnpaidOrderExpiryJob job;

    @Test
    void expiredUnpaidOrdersAreCancelledAndStockIsReleasedWhilePaidAndFreshOnesAreUntouched() throws Exception {
        jdbc.update("UPDATE products SET status = 'ACTIVE', stock_quantity = 20 WHERE id = ?::uuid", PRODUCT_ID);
        Cookie customer = users.newSession();
        String expired = placeOrder(customer, 2);
        String paidAndOld = placeOrder(customer, 3);
        String fresh = placeOrder(customer, 1);
        payments.pay(customer, paidAndOld);
        assertThat(stock()).isEqualTo(14);

        jdbc.update("UPDATE orders SET created_at = now() - interval '25 hours' WHERE id IN (?::uuid, ?::uuid)", expired, paidAndOld);
        job.cancelExpired();

        assertThat(statusOf(expired)).isEqualTo("CANCELLED");
        assertThat(statusOf(paidAndOld)).isEqualTo("PAID");
        assertThat(statusOf(fresh)).isEqualTo("PENDING_PAYMENT");
        assertThat(stock()).isEqualTo(16); // yalnızca süresi dolan siparişin 2 adedi iade edildi
        assertThat(jdbc.queryForObject("SELECT note FROM order_status_history WHERE order_id = ?::uuid AND to_status = 'CANCELLED'",
                String.class, expired)).isEqualTo(OrderPayments.EXPIRED_NOTE);

        job.cancelExpired(); // tekrar çalışırsa stok ikinci kez iade edilmez
        assertThat(stock()).isEqualTo(16);
    }

    private String placeOrder(Cookie session, int quantity) throws Exception {
        mockMvc.perform(post("/api/v1/cart/items").with(csrf()).cookie(session).contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":\"%s\",\"quantity\":%d}".formatted(PRODUCT_ID, quantity))).andExpect(status().isOk());
        String body = mockMvc.perform(post("/api/v1/orders").with(csrf()).cookie(session)
                .contentType(MediaType.APPLICATION_JSON).content(ADDRESS)).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private String statusOf(String orderId) {
        return jdbc.queryForObject("SELECT status FROM orders WHERE id = ?::uuid", String.class, orderId);
    }

    private int stock() {
        return jdbc.queryForObject("SELECT stock_quantity FROM products WHERE id = ?::uuid", Integer.class, PRODUCT_ID);
    }
}
