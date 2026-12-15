package com.zeytinova.dashboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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
class DashboardApiIntegrationTest {

    private static final String PRODUCT_ID = "ad230e64-e87c-59d0-9592-08ac52e06c81"; // 749,00
    private static final String ADDRESS = """
            {"shippingAddress":{"fullName":"Şerife Türksever","phone":"0532 123 45 67","city":"İzmir",
            "district":"Urla","addressLine":"Zeytin Sokak No: 5 Daire: 2","postalCode":"35430"}}""";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TestUsers users;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private TestPayments payments;

    @Test
    void dashboardIsAdminOnly() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/dashboard").cookie(users.newSession())).andExpect(status().isForbidden());
    }

    @Test
    void daysAreClampedAndSeriesHasNoGaps() throws Exception {
        Cookie admin = users.newAdmin().accessToken();
        mockMvc.perform(get("/api/v1/admin/dashboard").cookie(admin).param("days", "7"))
                .andExpect(jsonPath("$.days").value(7)).andExpect(jsonPath("$.dailySales.length()").value(7));
        mockMvc.perform(get("/api/v1/admin/dashboard").cookie(admin).param("days", "100000"))
                .andExpect(jsonPath("$.days").value(90)).andExpect(jsonPath("$.dailySales.length()").value(90));
        mockMvc.perform(get("/api/v1/admin/dashboard").cookie(admin).param("days", "0"))
                .andExpect(jsonPath("$.days").value(1)).andExpect(jsonPath("$.dailySales.length()").value(1));
    }

    @Test
    void onlyPaidOrdersCountAsRevenueAndStatusCountsFollowOrders() throws Exception {
        jdbc.update("UPDATE products SET status = 'ACTIVE', stock_quantity = 5, low_stock_threshold = 10 WHERE id = ?::uuid", PRODUCT_ID);
        Cookie admin = users.newAdmin().accessToken();
        String before = summary(admin);

        Cookie customer = users.newSession();
        String orderId = placeOrder(customer);
        String pending = summary(admin);
        assertThat(JsonPath.<Integer>read(pending, "$.ordersByStatus.PENDING_PAYMENT"))
                .isEqualTo(JsonPath.<Integer>read(before, "$.ordersByStatus.PENDING_PAYMENT") + 1);
        assertThat(revenue(pending)).isEqualTo(revenue(before)); // ödenmemiş sipariş gelir değil

        payments.pay(customer, orderId);

        String paid = summary(admin);
        assertThat(revenue(paid)).isEqualByComparingTo(revenue(before).add(new java.math.BigDecimal("749.00")));
        assertThat(JsonPath.<Integer>read(paid, "$.period.orders")).isEqualTo(JsonPath.<Integer>read(before, "$.period.orders") + 1);
        assertThat(JsonPath.<Integer>read(paid, "$.today.orders")).isEqualTo(JsonPath.<Integer>read(before, "$.today.orders") + 1);
        mockMvc.perform(get("/api/v1/admin/dashboard").cookie(admin))
                .andExpect(jsonPath("$.lowStock[*].productId", hasItem(PRODUCT_ID)))
                .andExpect(jsonPath("$.topProducts").isArray())
                .andExpect(jsonPath("$.catalog.activeProducts").isNumber());
    }

    private String placeOrder(Cookie session) throws Exception {
        mockMvc.perform(post("/api/v1/cart/items").with(csrf()).cookie(session).contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":\"%s\",\"quantity\":1}".formatted(PRODUCT_ID))).andExpect(status().isOk());
        String body = mockMvc.perform(post("/api/v1/orders").with(csrf()).cookie(session)
                .contentType(MediaType.APPLICATION_JSON).content(ADDRESS)).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private String summary(Cookie admin) throws Exception {
        return mockMvc.perform(get("/api/v1/admin/dashboard").cookie(admin)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private static java.math.BigDecimal revenue(String json) {
        return new java.math.BigDecimal(JsonPath.read(json, "$.period.revenue").toString());
    }
}
