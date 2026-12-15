package com.zeytinova.product;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.zeytinova.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** Flyway ile yüklenen 6 demo ürün üzerinde gerçek PostgreSQL ile uçtan uca test. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ProductApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsAllProductsWithHighlights() throws Exception {
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[0].highlights.length()").value(3));
    }

    @Test
    void filtersByCategory() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("category", "organik"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].category").value(org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("organik"))));
    }

    @Test
    void filtersByMultipleVolumes() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("volume", "1 L", "5 L"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void sortsByPriceAscending() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("sort", "price-asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].price").value(749.00))
                .andExpect(jsonPath("$[5].price").value(3499.00));
    }

    @Test
    void searchesByNameIgnoringCase() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("q", "ERKEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void treatsLikeWildcardsInSearchAsLiteralText() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("q", "%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void rejectsUnknownFilterValue() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("category", "bilinmeyen"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void rejectsTooLongSearchQuery() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("q", "a".repeat(101)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsProductBySlug() throws Exception {
        mockMvc.perform(get("/api/v1/products/naturel-sizma-zeytinyagi-750ml"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Naturel Sızma Zeytinyağı"))
                .andExpect(jsonPath("$.volume").value("750 ml"))
                .andExpect(jsonPath("$.price").value(749.00));
    }

    @Test
    void returnsProblemDetailForUnknownSlug() throws Exception {
        mockMvc.perform(get("/api/v1/products/yok"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Ürün bulunamadı: yok"));
    }

    @Test
    void deniesEverythingNotExplicitlyOpened() throws Exception {
        mockMvc.perform(get("/api/v1/baska-bir-yol"))
                .andExpect(status().is4xxClientError());
    }
}
