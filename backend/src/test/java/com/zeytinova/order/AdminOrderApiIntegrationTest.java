package com.zeytinova.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.zeytinova.TestcontainersConfiguration;
import com.zeytinova.support.TestPayments;
import com.zeytinova.support.TestUsers;
import com.zeytinova.support.TestUsers.Account;
import jakarta.servlet.http.Cookie;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, TestUsers.class, TestPayments.class})
class AdminOrderApiIntegrationTest {

    private static final String PRODUCT_ID = "ad230e64-e87c-59d0-9592-08ac52e06c81"; // Naturel 750 ml, 749,00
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

    private Cookie admin;

    @BeforeEach
    void setUp() throws Exception {
        admin = users.newAdmin().accessToken();
        jdbc.update("UPDATE products SET status = 'ACTIVE', stock_quantity = 50 WHERE id = ?::uuid", PRODUCT_ID);
    }

    @Test
    void orderManagementRequiresAdminRole() throws Exception {
        UUID id = UUID.randomUUID();
        Cookie user = users.newSession();
        mockMvc.perform(get("/api/v1/admin/orders")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/orders").cookie(user)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/orders/{id}", id).cookie(user)).andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/v1/admin/orders/{id}/status", id).with(csrf()).cookie(user)
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"PAID\"}")).andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/admin/orders/{id}/note", id).with(csrf()).cookie(user)
                .contentType(MediaType.APPLICATION_JSON).content("{\"adminNote\":\"x\"}")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/dashboard").cookie(user)).andExpect(status().isForbidden());
    }

    @Test
    void orderMovesThroughTheWholeLifecycleWithHistoryAndTracking() throws Exception {
        Account customer = users.newAccount();
        String orderId = placeOrder(customer.accessToken(), 2);

        mockMvc.perform(get("/api/v1/admin/orders/{id}", orderId).cookie(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"))
                .andExpect(jsonPath("$.customer.email").value(customer.email()))
                .andExpect(jsonPath("$.allowedNextStatuses[*]", hasItems("CANCELLED")))
                .andExpect(jsonPath("$.allowedNextStatuses[*]", not(hasItem("PAID"))))
                .andExpect(jsonPath("$.items.length()").value(1));

        changeStatus(orderId, "{\"status\":\"SHIPPED\"}").andExpect(status().isConflict()); // aşama atlanamaz
        changeStatus(orderId, "{\"status\":\"PAID\"}").andExpect(status().isBadRequest()); // ödeme elle alınmış sayılamaz
        payments.pay(customer.accessToken(), orderId);
        changeStatus(orderId, "{\"status\":\"PREPARING\",\"note\":\"Paketleniyor\"}").andExpect(status().isOk());
        changeStatus(orderId, "{\"status\":\"SHIPPED\"}").andExpect(status().isBadRequest()); // takip no zorunlu
        changeStatus(orderId, "{\"status\":\"SHIPPED\",\"trackingNumber\":\"TR123456\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.trackingNumber").value("TR123456"));
        changeStatus(orderId, "{\"status\":\"CANCELLED\"}").andExpect(status().isConflict()); // yoldaki sipariş iptal edilemez
        changeStatus(orderId, "{\"status\":\"DELIVERED\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.allowedNextStatuses.length()").value(0))
                .andExpect(jsonPath("$.history.length()").value(5))
                .andExpect(jsonPath("$.history[0].to").value("PENDING_PAYMENT"))
                .andExpect(jsonPath("$.history[2].note").value("Paketleniyor"))
                .andExpect(jsonPath("$.history[4].actorEmail").isNotEmpty());
        changeStatus(orderId, "{\"status\":\"PREPARING\"}").andExpect(status().isConflict()); // son durumdan çıkılamaz

        mockMvc.perform(get("/api/v1/orders/{id}", orderId).cookie(customer.accessToken()))
                .andExpect(jsonPath("$.status").value("DELIVERED")).andExpect(jsonPath("$.trackingNumber").value("TR123456"))
                .andExpect(jsonPath("$.adminNote").doesNotExist());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM audit_logs WHERE entity_id = ? AND action = 'ORDER_STATUS_CHANGED'",
                Integer.class, orderId)).isEqualTo(3);
    }

    @Test
    void cancellingRestoresStockExactlyOnce() throws Exception {
        String orderId = placeOrder(users.newSession(), 3);
        assertThat(stock()).isEqualTo(47);

        changeStatus(orderId, "{\"status\":\"CANCELLED\",\"note\":\"Müşteri istedi\"}").andExpect(status().isOk());
        changeStatus(orderId, "{\"status\":\"CANCELLED\"}").andExpect(status().isConflict());

        assertThat(stock()).isEqualTo(50);
        assertThat(jdbc.queryForList("SELECT delta FROM stock_movements WHERE order_id = ?::uuid AND reason = 'ORDER_CANCELLED'",
                Integer.class, orderId)).containsExactly(3);
    }

    @Test
    void concurrentCancellationsRestoreStockOnlyOnce() throws Exception {
        String orderId = placeOrder(users.newSession(), 4);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Callable<Integer> cancel = () -> changeStatus(orderId, "{\"status\":\"CANCELLED\"}")
                    .andReturn().getResponse().getStatus();
            var first = pool.submit(cancel);
            var second = pool.submit(cancel);
            assertThat(List.of(first.get(), second.get())).containsExactlyInAnyOrder(200, 409);
        } finally {
            pool.shutdown();
        }
        assertThat(stock()).isEqualTo(50);
    }

    @Test
    void customerCanCancelOnlyOwnUnpaidOrder() throws Exception {
        Cookie owner = users.newSession();
        String orderId = placeOrder(owner, 1);

        mockMvc.perform(post("/api/v1/orders/{id}/cancel", orderId).with(csrf()).cookie(users.newSession()))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/orders/{id}/cancel", orderId).with(csrf()).cookie(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
        assertThat(stock()).isEqualTo(50);

        String paid = placeOrder(owner, 1);
        payments.pay(owner, paid);
        mockMvc.perform(post("/api/v1/orders/{id}/cancel", paid).with(csrf()).cookie(owner))
                .andExpect(status().isConflict());
    }

    @Test
    void listSupportsSearchFiltersSortingAndPaging() throws Exception {
        Account alice = users.newAccount("alice-" + UUID.randomUUID() + "@example.com", "Alice Aranan");
        String first = placeOrder(alice.accessToken(), 1);   // 749
        String second = placeOrder(alice.accessToken(), 3);  // 2247
        payments.pay(alice.accessToken(), second);
        placeOrder(users.newSession(), 1);                   // başka müşteri

        String byEmail = search("q", alice.email().toUpperCase(java.util.Locale.ROOT));
        assertThat(JsonPath.<Integer>read(byEmail, "$.totalItems")).isEqualTo(2);

        mockMvc.perform(get("/api/v1/admin/orders").cookie(admin).param("q", first.substring(0, 8).toUpperCase(java.util.Locale.ROOT)))
                .andExpect(jsonPath("$.items[*].id", hasItem(first)));
        mockMvc.perform(get("/api/v1/admin/orders").cookie(admin).param("q", alice.email()).param("status", "PAID"))
                .andExpect(jsonPath("$.totalItems").value(1)).andExpect(jsonPath("$.items[0].id").value(second));
        mockMvc.perform(get("/api/v1/admin/orders").cookie(admin).param("q", alice.email()).param("minTotal", "1000"))
                .andExpect(jsonPath("$.totalItems").value(1)).andExpect(jsonPath("$.items[0].itemCount").value(3));
        mockMvc.perform(get("/api/v1/admin/orders").cookie(admin).param("q", alice.email()).param("sort", "total-asc"))
                .andExpect(jsonPath("$.items[0].id").value(first));
        mockMvc.perform(get("/api/v1/admin/orders").cookie(admin).param("q", alice.email()).param("size", "1").param("page", "1"))
                .andExpect(jsonPath("$.items.length()").value(1)).andExpect(jsonPath("$.totalPages").value(2));
        mockMvc.perform(get("/api/v1/admin/orders").cookie(admin).param("q", alice.email()).param("from", "2999-01-01"))
                .andExpect(jsonPath("$.totalItems").value(0));
        mockMvc.perform(get("/api/v1/admin/orders").cookie(admin).param("q", alice.email())
                        .param("from", "2000-01-01").param("to", "2999-01-01"))
                .andExpect(jsonPath("$.totalItems").value(2));
        mockMvc.perform(get("/api/v1/admin/orders").cookie(admin).param("q", "%")).andExpect(jsonPath("$.totalItems").value(0));
        mockMvc.perform(get("/api/v1/admin/orders").cookie(admin).param("status", "NOPE")).andExpect(status().isBadRequest());
    }

    @Test
    void adminNoteIsStoredAuditedAndHiddenFromCustomer() throws Exception {
        Cookie customer = users.newSession();
        String orderId = placeOrder(customer, 1);

        mockMvc.perform(put("/api/v1/admin/orders/{id}/note", orderId).with(csrf()).cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"adminNote\":\"  Aranacak  \"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.adminNote").value("Aranacak"));
        mockMvc.perform(put("/api/v1/admin/orders/{id}/note", orderId).with(csrf()).cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"adminNote\":\"" + "x".repeat(1001) + "\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/orders/{id}", orderId).cookie(customer)).andExpect(jsonPath("$.adminNote").doesNotExist());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM audit_logs WHERE entity_id = ? AND action = 'ORDER_NOTE_UPDATED'",
                Integer.class, orderId)).isEqualTo(1);
    }

    @Test
    void unknownOrderIs404() throws Exception {
        mockMvc.perform(get("/api/v1/admin/orders/{id}", UUID.randomUUID()).cookie(admin)).andExpect(status().isNotFound());
        changeStatus(UUID.randomUUID().toString(), "{\"status\":\"PREPARING\"}").andExpect(status().isNotFound());
    }

    // ---------- yardımcılar ----------

    private String placeOrder(Cookie session, int quantity) throws Exception {
        mockMvc.perform(post("/api/v1/cart/items").with(csrf()).cookie(session).contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":\"%s\",\"quantity\":%d}".formatted(PRODUCT_ID, quantity))).andExpect(status().isOk());
        String body = mockMvc.perform(post("/api/v1/orders").with(csrf()).cookie(session)
                        .contentType(MediaType.APPLICATION_JSON).content(ADDRESS))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions changeStatus(String orderId, String json) throws Exception {
        return mockMvc.perform(patch("/api/v1/admin/orders/{id}/status", orderId).with(csrf()).cookie(admin)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private String search(String param, String value) throws Exception {
        return mockMvc.perform(get("/api/v1/admin/orders").cookie(admin).param(param, value))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private int stock() {
        return jdbc.queryForObject("SELECT stock_quantity FROM products WHERE id = ?::uuid", Integer.class, PRODUCT_ID);
    }
}
