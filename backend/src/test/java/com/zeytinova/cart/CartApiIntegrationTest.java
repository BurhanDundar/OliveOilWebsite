package com.zeytinova.cart;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.zeytinova.TestcontainersConfiguration;
import com.zeytinova.support.TestUsers;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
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
class CartApiIntegrationTest {

    private static final String NATUREL_750 = "ad230e64-e87c-59d0-9592-08ac52e06c81"; // 749,00
    private static final String ORGANIK_5L = "7815a5a7-e713-5eac-824a-515ef5fea0f6"; // 3299,00

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TestUsers users;
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void cartRequiresLogin() throws Exception {
        mockMvc.perform(get("/api/v1/cart")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/cart/items").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(addBody(NATUREL_750, 1))).andExpect(status().isUnauthorized());
    }

    @Test
    void newUserHasEmptyCart() throws Exception {
        mockMvc.perform(get("/api/v1/cart").cookie(users.newSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.itemCount").value(0))
                .andExpect(jsonPath("$.subtotal").value(0));
    }

    @Test
    void addingSameProductTwiceAccumulatesQuantityAndCalculatesTotalsOnServer() throws Exception {
        Cookie session = users.newSession();
        add(session, NATUREL_750, 2).andExpect(status().isOk());
        add(session, NATUREL_750, 1).andExpect(status().isOk());

        add(session, ORGANIK_5L, 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].quantity").value(3))
                .andExpect(jsonPath("$.items[0].lineTotal").value(2247.00))
                .andExpect(jsonPath("$.itemCount").value(4))
                .andExpect(jsonPath("$.subtotal").value(5546.00));
    }

    @Test
    void quantityIsCappedAtMaximum() throws Exception {
        setStock(NATUREL_750, 1000);
        Cookie session = users.newSession();
        add(session, NATUREL_750, 90).andExpect(status().isOk());

        add(session, NATUREL_750, 50)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(99));
    }

    @Test
    void cannotAddMoreThanAvailableStock() throws Exception {
        setStock(ORGANIK_5L, 2);
        Cookie session = users.newSession();

        add(session, ORGANIK_5L, 2).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].availableQuantity").value(2));
        add(session, ORGANIK_5L, 1).andExpect(status().isConflict());

        setStock(ORGANIK_5L, 100);
    }

    @Test
    void updateQuantitySetsExactValue() throws Exception {
        Cookie session = users.newSession();
        add(session, NATUREL_750, 5).andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/cart/items/" + NATUREL_750).with(csrf()).cookie(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.subtotal").value(1498.00));
    }

    @Test
    void updatingItemNotInCartReturns404() throws Exception {
        mockMvc.perform(patch("/api/v1/cart/items/" + NATUREL_750).with(csrf()).cookie(users.newSession())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantity\":2}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void removeDeletesItemAndIsIdempotent() throws Exception {
        Cookie session = users.newSession();
        add(session, NATUREL_750, 1).andExpect(status().isOk());

        for (int attempt = 0; attempt < 2; attempt++) {
            mockMvc.perform(delete("/api/v1/cart/items/" + NATUREL_750).with(csrf()).cookie(session))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items").isEmpty());
        }
    }

    @Test
    void cartsAreIsolatedBetweenUsers() throws Exception {
        add(users.newSession(), NATUREL_750, 1).andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/cart").cookie(users.newSession()))
                .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void unknownProductReturns404() throws Exception {
        add(users.newSession(), UUID.randomUUID().toString(), 1).andExpect(status().isNotFound());
    }

    @Test
    void invalidQuantityReturns400() throws Exception {
        Cookie session = users.newSession();
        add(session, NATUREL_750, 0).andExpect(status().isBadRequest());
        add(session, NATUREL_750, 100).andExpect(status().isBadRequest());
        add(session, NATUREL_750, -3).andExpect(status().isBadRequest());
    }

    @Test
    void malformedProductIdReturns400() throws Exception {
        mockMvc.perform(delete("/api/v1/cart/items/not-a-uuid").with(csrf()).cookie(users.newSession()))
                .andExpect(status().isBadRequest());
    }

    private void setStock(String productId, int quantity) {
        jdbc.update("UPDATE products SET stock_quantity = ? WHERE id = ?::uuid", quantity, productId);
    }

    private ResultActions add(Cookie session, String productId, int quantity) throws Exception {
        return mockMvc.perform(post("/api/v1/cart/items").with(csrf()).cookie(session)
                .contentType(MediaType.APPLICATION_JSON).content(addBody(productId, quantity)));
    }

    private static String addBody(String productId, int quantity) {
        return "{\"productId\":\"%s\",\"quantity\":%d}".formatted(productId, quantity);
    }
}
