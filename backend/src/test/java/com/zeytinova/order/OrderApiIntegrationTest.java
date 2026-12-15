package com.zeytinova.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.zeytinova.TestcontainersConfiguration;
import com.zeytinova.support.TestUsers;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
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
@Import({TestcontainersConfiguration.class, TestUsers.class})
class OrderApiIntegrationTest {

    private static final String NATUREL_750 = "ad230e64-e87c-59d0-9592-08ac52e06c81"; // 749,00
    private static final String ORGANIK_5L = "7815a5a7-e713-5eac-824a-515ef5fea0f6"; // 3299,00
    private static final String VALID_ADDRESS = """
            {"shippingAddress":{"fullName":"Şerife Türksever","phone":"0532 123 45 67","city":"İzmir",
            "district":"Urla","addressLine":"Zeytin Sokak No: 5 Daire: 2","postalCode":"35430"}}""";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TestUsers users;
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void ordersRequireLogin() throws Exception {
        mockMvc.perform(get("/api/v1/orders")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/orders").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(VALID_ADDRESS)).andExpect(status().isUnauthorized());
    }

    @Test
    void placeOrderSnapshotsPricesComputesTotalAndEmptiesCart() throws Exception {
        Cookie session = users.newSession();
        addToCart(session, NATUREL_750, 2);
        addToCart(session, ORGANIK_5L, 1);

        placeOrder(session, VALID_ADDRESS)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"))
                .andExpect(jsonPath("$.total").value(4797.00))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.shippingAddress.city").value("İzmir"));

        mockMvc.perform(get("/api/v1/cart").cookie(session)).andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void orderKeepsPriceEvenIfProductPriceChangesLater() throws Exception {
        Cookie session = users.newSession();
        addToCart(session, NATUREL_750, 1);
        String orderId = placeOrder(session, VALID_ADDRESS).andReturn().getResponse().getContentAsString()
                .replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        jdbc.update("UPDATE products SET price = 999.00 WHERE id = ?::uuid", NATUREL_750);
        try {
            mockMvc.perform(get("/api/v1/orders/" + orderId).cookie(session))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.total").value(749.00))
                    .andExpect(jsonPath("$.items[0].unitPrice").value(749.00));
        } finally {
            jdbc.update("UPDATE products SET price = 749.00 WHERE id = ?::uuid", NATUREL_750);
        }
    }

    @Test
    void emptyCartCannotBeOrdered() throws Exception {
        placeOrder(users.newSession(), VALID_ADDRESS).andExpect(status().isBadRequest());
    }

    @Test
    void invalidAddressReturnsFieldErrorsAndKeepsCart() throws Exception {
        Cookie session = users.newSession();
        addToCart(session, NATUREL_750, 1);

        placeOrder(session, """
                {"shippingAddress":{"fullName":"","phone":"abc","city":"İzmir","district":"Urla",
                "addressLine":"kısa","postalCode":"12"}}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['shippingAddress.fullName']").exists())
                .andExpect(jsonPath("$.errors['shippingAddress.phone']").exists())
                .andExpect(jsonPath("$.errors['shippingAddress.addressLine']").exists())
                .andExpect(jsonPath("$.errors['shippingAddress.postalCode']").exists());

        mockMvc.perform(get("/api/v1/cart").cookie(session)).andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void missingAddressReturns400() throws Exception {
        placeOrder(users.newSession(), "{}").andExpect(status().isBadRequest());
    }

    @Test
    void userSeesOnlyOwnOrders() throws Exception {
        Cookie owner = users.newSession();
        addToCart(owner, NATUREL_750, 1);
        String orderId = placeOrder(owner, VALID_ADDRESS).andReturn().getResponse().getContentAsString()
                .replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");
        Cookie stranger = users.newSession();

        mockMvc.perform(get("/api/v1/orders/" + orderId).cookie(owner)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/orders/" + orderId).cookie(stranger)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/orders").cookie(stranger)).andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/v1/orders").cookie(owner)).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void unknownOrderReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/orders/" + UUID.randomUUID()).cookie(users.newSession()))
                .andExpect(status().isNotFound());
    }

    @Test
    void concurrentCheckoutsOfSameCartCreateOnlyOneOrder() throws Exception {
        Cookie session = users.newSession();
        addToCart(session, NATUREL_750, 1);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Callable<Integer> checkout = () -> placeOrder(session, VALID_ADDRESS).andReturn().getResponse().getStatus();
            Future<Integer> first = pool.submit(checkout);
            Future<Integer> second = pool.submit(checkout);

            assertThat(java.util.List.of(first.get(), second.get())).containsExactlyInAnyOrder(201, 400);
        } finally {
            pool.shutdown();
        }
    }

    private void addToCart(Cookie session, String productId, int quantity) throws Exception {
        mockMvc.perform(post("/api/v1/cart/items").with(csrf()).cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":\"%s\",\"quantity\":%d}".formatted(productId, quantity)))
                .andExpect(status().isOk());
    }

    private ResultActions placeOrder(Cookie session, String body) throws Exception {
        return mockMvc.perform(post("/api/v1/orders").with(csrf()).cookie(session)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
