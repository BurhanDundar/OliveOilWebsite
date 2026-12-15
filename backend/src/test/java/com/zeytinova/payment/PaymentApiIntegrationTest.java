package com.zeytinova.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.zeytinova.TestcontainersConfiguration;
import com.zeytinova.order.OrderPayments;
import com.zeytinova.support.TestPayments;
import com.zeytinova.support.TestUsers;
import jakarta.servlet.http.Cookie;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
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
class PaymentApiIntegrationTest {

    private static final String PRODUCT_ID = "ad230e64-e87c-59d0-9592-08ac52e06c81"; // Naturel 750 ml, 749,00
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
    private PaymentProvider provider;
    @Autowired
    private PaymentReconciliationJob reconciliationJob;
    @Autowired
    private OrderPayments orderPayments;

    @BeforeEach
    void setUp() {
        jdbc.update("UPDATE products SET status = 'ACTIVE', stock_quantity = 50 WHERE id = ?::uuid", PRODUCT_ID);
    }

    @Test
    void startingPaymentRequiresLoginAndOwnership() throws Exception {
        Cookie owner = users.newSession();
        String orderId = placeOrder(owner);

        mockMvc.perform(post("/api/v1/orders/{id}/payments", orderId).with(csrf())).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/orders/{id}/payments", orderId).with(csrf()).cookie(users.newSession()))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/orders/{id}/payments", UUID.randomUUID()).with(csrf()).cookie(owner))
                .andExpect(status().isNotFound());
    }

    @Test
    void successfulPaymentMarksOrderPaidAndIsIdempotent() throws Exception {
        Cookie customer = users.newSession();
        String orderId = placeOrder(customer);
        String token = payments.start(customer, orderId);

        payments.complete(customer, token, true);
        payments.complete(customer, token, true); // tekrar: yeni bir şey olmaz

        assertThat(orderStatus(orderId)).isEqualTo("PAID");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM order_status_history WHERE order_id = ?::uuid AND to_status = 'PAID'",
                Integer.class, orderId)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT status FROM payments WHERE provider_token = ?", String.class, token))
                .isEqualTo("SUCCEEDED");

        // Ödenmiş sipariş için yeniden ödeme başlatılamaz.
        mockMvc.perform(post("/api/v1/orders/{id}/payments", orderId).with(csrf()).cookie(customer))
                .andExpect(status().isConflict());

        Cookie admin = users.newAdmin().accessToken();
        mockMvc.perform(get("/api/v1/admin/orders/{id}/payments", orderId).cookie(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("SUCCEEDED"))
                .andExpect(jsonPath("$[0].amount").value(749.00))
                .andExpect(jsonPath("$[0].provider").value("fake"));
        mockMvc.perform(get("/api/v1/admin/orders/{id}/payments", orderId).cookie(customer)).andExpect(status().isForbidden());
    }

    @Test
    void failedPaymentLeavesOrderPendingAndCanBeRetried() throws Exception {
        Cookie customer = users.newSession();
        String orderId = placeOrder(customer);

        payments.complete(customer, payments.start(customer, orderId), false);
        assertThat(orderStatus(orderId)).isEqualTo("PENDING_PAYMENT");
        assertThat(jdbc.queryForList("SELECT status FROM payments WHERE order_id = ?::uuid", String.class, orderId))
                .containsExactly("FAILED");

        payments.pay(customer, orderId); // ikinci deneme başarılı
        assertThat(orderStatus(orderId)).isEqualTo("PAID");
    }

    @Test
    void anotherUserCannotCompleteSomeoneElsesPayment() throws Exception {
        Cookie owner = users.newSession();
        String token = payments.start(owner, placeOrder(owner));

        mockMvc.perform(post("/api/v1/payments/fake/{token}/complete", token).with(csrf()).cookie(users.newSession())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"success\":true}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/payments/fake/{token}/complete", "yok").with(csrf()).cookie(owner)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"success\":true}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void paymentCompletedAfterOrderWasCancelledNeedsReviewAndDoesNotRevivetheOrder() throws Exception {
        Cookie customer = users.newSession();
        String orderId = placeOrder(customer);
        String token = payments.start(customer, orderId);

        // Ödeme sayfası açıkken sipariş süre aşımıyla iptal edilir.
        assertThat(orderPayments.cancelIfStillUnpaid(UUID.fromString(orderId), Instant.now().plusSeconds(3600))).isTrue();
        payments.complete(customer, token, true);

        assertThat(orderStatus(orderId)).isEqualTo("CANCELLED");
        assertThat(jdbc.queryForObject("SELECT status FROM payments WHERE provider_token = ?", String.class, token))
                .isEqualTo("REVIEW_REQUIRED");
        assertThat(jdbc.queryForObject("SELECT stock_quantity FROM products WHERE id = ?::uuid", Integer.class, PRODUCT_ID))
                .isEqualTo(50); // iptal stoğu iade etti, ödeme siparişi canlandırmadı
    }

    @Test
    void reconciliationJobFinishesPaymentsWhoseCustomerNeverCameBack() throws Exception {
        Cookie customer = users.newSession();
        String orderId = placeOrder(customer);
        String token = payments.start(customer, orderId);
        ((FakePaymentProvider) provider).recordChoice(token, true); // müşteri ödedi ama siteye dönmedi

        reconciliationJob.reconcile();
        assertThat(orderStatus(orderId)).as("çok yeni ödemeler beklenir").isEqualTo("PENDING_PAYMENT");

        jdbc.update("UPDATE payments SET created_at = now() - interval '10 minutes' WHERE provider_token = ?", token);
        assertThat(reconciliationJob.reconcile()).isGreaterThanOrEqualTo(1);
        assertThat(orderStatus(orderId)).isEqualTo("PAID");
    }

    @Test
    void paymentEndpointsAreListedWithoutExposingSecrets() throws Exception {
        Cookie customer = users.newSession();
        mockMvc.perform(post("/api/v1/orders/{id}/payments", placeOrder(customer)).with(csrf()).cookie(customer))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.redirectUrl").value(containsString("/odeme/test?token=fake_")));
    }

    private String placeOrder(Cookie session) throws Exception {
        mockMvc.perform(post("/api/v1/cart/items").with(csrf()).cookie(session).contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":\"%s\",\"quantity\":1}".formatted(PRODUCT_ID))).andExpect(status().isOk());
        String body = mockMvc.perform(post("/api/v1/orders").with(csrf()).cookie(session)
                        .contentType(MediaType.APPLICATION_JSON).content(ADDRESS))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private String orderStatus(String orderId) {
        return jdbc.queryForObject("SELECT status FROM orders WHERE id = ?::uuid", String.class, orderId);
    }
}
