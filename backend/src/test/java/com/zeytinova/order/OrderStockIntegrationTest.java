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
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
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

/** Sepet ve sipariş akışında stok kurallarının (düşme, yetersiz stok, eşzamanlılık, arşiv) doğrulanması. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, TestUsers.class})
class OrderStockIntegrationTest {

    /** Diğer testlerle çakışmasın diye yalnızca bu sınıfın kullandığı tohum ürün. */
    private static final String PRODUCT_SLUG = "erken-hasat-zeytinyagi-5l";
    private static final String ADDRESS = """
            {"shippingAddress":{"fullName":"Şerife Türksever","phone":"0532 123 45 67","city":"İzmir",
            "district":"Urla","addressLine":"Zeytin Sokak No: 5 Daire: 2","postalCode":"35430"}}""";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TestUsers users;
    @Autowired
    private JdbcTemplate jdbc;

    private String productId;

    @BeforeEach
    void resetProduct() {
        productId = jdbc.queryForObject("SELECT id::text FROM products WHERE slug = ?", String.class, PRODUCT_SLUG);
        jdbc.update("UPDATE products SET status = 'ACTIVE', stock_quantity = 10 WHERE id = ?::uuid", productId);
    }

    @Test
    void successfulOrderDeductsStockAndRecordsMovement() throws Exception {
        Cookie session = users.newSession();
        addToCart(session, 3).andExpect(status().isOk());

        placeOrder(session).andExpect(status().isCreated());

        assertThat(stock()).isEqualTo(7);
        List<Integer> deltas = jdbc.queryForList(
                "SELECT delta FROM stock_movements WHERE product_id = ?::uuid AND reason = 'ORDER_PLACED'",
                Integer.class, productId);
        assertThat(deltas).contains(-3);
    }

    @Test
    void checkoutFailsAtomicallyWhenStockDroppedAfterAddingToCart() throws Exception {
        Cookie session = users.newSession();
        addToCart(session, 3).andExpect(status().isOk());
        jdbc.update("UPDATE products SET stock_quantity = 2 WHERE id = ?::uuid", productId);

        placeOrder(session).andExpect(status().isConflict());

        assertThat(stock()).isEqualTo(2);
        mockMvc.perform(get("/api/v1/cart").cookie(session))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].available").value(false));
        mockMvc.perform(get("/api/v1/orders").cookie(session)).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void lastItemCanBeBoughtByOnlyOneOfTwoConcurrentCustomers() throws Exception {
        jdbc.update("UPDATE products SET stock_quantity = 1 WHERE id = ?::uuid", productId);
        Cookie first = users.newSession();
        Cookie second = users.newSession();
        addToCart(first, 1).andExpect(status().isOk());
        addToCart(second, 1).andExpect(status().isOk());

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Integer> a = pool.submit(checkout(first));
            Future<Integer> b = pool.submit(checkout(second));

            assertThat(List.of(a.get(), b.get())).containsExactlyInAnyOrder(201, 409);
        } finally {
            pool.shutdown();
        }
        assertThat(stock()).isZero();
    }

    @Test
    void archivedProductCannotBeAddedAndBlocksCheckout() throws Exception {
        Cookie session = users.newSession();
        addToCart(session, 1).andExpect(status().isOk());
        jdbc.update("UPDATE products SET status = 'ARCHIVED' WHERE id = ?::uuid", productId);

        addToCart(users.newSession(), 1).andExpect(status().isNotFound());
        placeOrder(session).andExpect(status().isConflict());
        assertThat(stock()).isEqualTo(10);
    }

    private int stock() {
        return jdbc.queryForObject("SELECT stock_quantity FROM products WHERE id = ?::uuid", Integer.class, productId);
    }

    private Callable<Integer> checkout(Cookie session) {
        return () -> placeOrder(session).andReturn().getResponse().getStatus();
    }

    private ResultActions addToCart(Cookie session, int quantity) throws Exception {
        return mockMvc.perform(post("/api/v1/cart/items").with(csrf()).cookie(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":\"%s\",\"quantity\":%d}".formatted(productId, quantity)));
    }

    private ResultActions placeOrder(Cookie session) throws Exception {
        return mockMvc.perform(post("/api/v1/orders").with(csrf()).cookie(session)
                .contentType(MediaType.APPLICATION_JSON).content(ADDRESS));
    }
}
