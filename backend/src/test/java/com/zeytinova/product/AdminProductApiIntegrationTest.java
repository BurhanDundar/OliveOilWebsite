package com.zeytinova.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.zeytinova.TestcontainersConfiguration;
import com.zeytinova.support.InMemoryImageStorage;
import com.zeytinova.support.StorageTestConfiguration;
import com.zeytinova.support.TestUsers;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, TestUsers.class, StorageTestConfiguration.class})
class AdminProductApiIntegrationTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0};
    private static final byte[] WEBP = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'};

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TestUsers users;
    @Autowired
    private InMemoryImageStorage storage;

    private Cookie admin;

    @BeforeEach
    void setUp() throws Exception {
        admin = users.newAdmin().accessToken();
    }

    // ---------- yetkilendirme ----------

    @Test
    void adminProductEndpointsRequireAdminRole() throws Exception {
        mockMvc.perform(get("/api/v1/admin/products")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/products").cookie(users.newSession())).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/admin/products").with(csrf()).cookie(users.newSession())
                .contentType(MediaType.APPLICATION_JSON).content(productJson("X", "100.00", null)))
                .andExpect(status().isForbidden());
        mockMvc.perform(multipart("/api/v1/admin/products/{id}/images", UUID.randomUUID())
                .file(new MockMultipartFile("file", "a.png", "image/png", PNG)).with(csrf()).cookie(users.newSession()))
                .andExpect(status().isForbidden());
    }

    // ---------- oluşturma, yayınlama, görünürlük ----------

    @Test
    void newProductIsDraftWithGeneratedSlugAndSkuAndInitialStockAndInvisibleToStorefront() throws Exception {
        String name = "Deneme Ürünü " + UUID.randomUUID().toString().substring(0, 6);
        ResultActions created = create(name, "120.50", null, 25).andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.stockQuantity").value(25))
                .andExpect(jsonPath("$.sku").value(startsWith("ZYT-")))
                .andExpect(jsonPath("$.slug").value(startsWith("deneme-urunu-")))
                .andExpect(jsonPath("$.slug").value(containsString("750ml")))
                .andExpect(jsonPath("$.price").value(120.50));
        String slug = JsonPath.read(created.andReturn().getResponse().getContentAsString(), "$.slug");

        mockMvc.perform(get("/api/v1/products/" + slug)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/products").param("q", name))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void publishingNeedsAnImageThenProductBecomesVisibleWithDiscountAndStockInfo() throws Exception {
        String id = createProductId("Yayın Testi", "800.00", "1000.00", 10);

        changeStatus(id, "ACTIVE").andExpect(status().isConflict());

        upload(id, "foto.png", PNG, "Ön yüz").andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].url").value(startsWith(InMemoryImageStorage.BASE_URL + "/products/" + id + "/")))
                .andExpect(jsonPath("$[0].alt").value("Ön yüz"));
        changeStatus(id, "ACTIVE").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ACTIVE"));

        String slug = JsonPath.read(fetchAdmin(id).getContentAsString(), "$.slug");
        mockMvc.perform(get("/api/v1/products/" + slug))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(800.00))
                .andExpect(jsonPath("$.oldPrice").value(1000.00))
                .andExpect(jsonPath("$.discountPercent").value(20))
                .andExpect(jsonPath("$.inStock").value(true))
                .andExpect(jsonPath("$.image").value(containsString("/products/" + id + "/")))
                .andExpect(jsonPath("$.images.length()").value(1))
                .andExpect(jsonPath("$.stockQuantity").doesNotExist())
                .andExpect(jsonPath("$.sku").doesNotExist());
    }

    @Test
    void archivingHidesProductFromStorefrontAgain() throws Exception {
        String id = createPublishedProduct("Arşiv Testi");
        String slug = JsonPath.read(fetchAdmin(id).getContentAsString(), "$.slug");
        mockMvc.perform(get("/api/v1/products/" + slug)).andExpect(status().isOk());

        changeStatus(id, "ARCHIVED").andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/products/" + slug)).andExpect(status().isNotFound());
    }

    // ---------- doğrulama ----------

    @Test
    void invalidProductsAreRejectedWithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/admin/products").with(csrf()).cookie(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","category":"naturel-sizma","volume":"750 ml","price":-5,"shortDescription":"x"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.price").exists());

        create("Fiyat Sorunu", "100.00", "100.00", 1).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.compareAtPriceAbovePrice").exists());
        create("Fiyat Sorunu", "100.00", "90.00", 1).andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/admin/products").with(csrf()).cookie(admin).contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("Kategori", "10.00", null).replace("naturel-sizma", "yok")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(containsString("kategori")));
        create("Çok Basamak", "10.005", null, 1).andExpect(status().isBadRequest());
    }

    @Test
    void duplicateSkuAndSlugAreConflicts() throws Exception {
        String sku = "SKU-" + UUID.randomUUID().toString().substring(0, 8);
        String slug = "slug-" + UUID.randomUUID().toString().substring(0, 8);
        postProduct(productJson("Birinci", "10.00", null, sku, slug, 1)).andExpect(status().isCreated());

        postProduct(productJson("İkinci", "10.00", null, sku, null, 1)).andExpect(status().isConflict());
        postProduct(productJson("Üçüncü", "10.00", null, null, slug, 1)).andExpect(status().isConflict());
    }

    @Test
    void sameNameAndVolumeGetsNumberedSlug() throws Exception {
        String name = "Aynı Ad " + UUID.randomUUID().toString().substring(0, 6);
        String first = JsonPath.read(create(name, "10.00", null, 1).andReturn().getResponse().getContentAsString(), "$.slug");
        String second = JsonPath.read(create(name, "10.00", null, 1).andReturn().getResponse().getContentAsString(), "$.slug");

        assertThat(second).isEqualTo(first + "-2");
    }

    // ---------- güncelleme ----------

    @Test
    void updateChangesFieldsRemovesDiscountAndIsAudited() throws Exception {
        String id = createProductId("Güncelleme", "500.00", "600.00", 3);

        mockMvc.perform(put("/api/v1/admin/products/" + id).with(csrf()).cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("Güncelleme Yeni Ad", "550.00", null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Güncelleme Yeni Ad"))
                .andExpect(jsonPath("$.price").value(550.00))
                .andExpect(jsonPath("$.compareAtPrice").doesNotExist())
                .andExpect(jsonPath("$.discountPercent").value(0))
                .andExpect(jsonPath("$.stockQuantity").value(3)); // güncelleme stoğa dokunmaz

        mockMvc.perform(get("/api/v1/admin/audit-logs").cookie(admin).param("action", "PRODUCT_UPDATED"))
                .andExpect(jsonPath("$.items[0].entityId").value(id))
                .andExpect(jsonPath("$.items[0].details").value(containsString("fiyat 500.00 → 550.00")));
    }

    @Test
    void updateCannotTakeAnotherProductsSku() throws Exception {
        String otherSku = "TAKEN-" + UUID.randomUUID().toString().substring(0, 6);
        postProduct(productJson("Sahip", "10.00", null, otherSku, null, 1)).andExpect(status().isCreated());
        String id = createProductId("Hırsız", "10.00", null, 1);

        mockMvc.perform(put("/api/v1/admin/products/" + id).with(csrf()).cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("Hırsız", "10.00", null, otherSku, null, 1)))
                .andExpect(status().isConflict());
    }

    @Test
    void unknownProductReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/admin/products/" + UUID.randomUUID()).cookie(admin)).andExpect(status().isNotFound());
        mockMvc.perform(put("/api/v1/admin/products/" + UUID.randomUUID()).with(csrf()).cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON).content(productJson("X", "10.00", null)))
                .andExpect(status().isNotFound());
    }

    // ---------- stok ----------

    @Test
    void stockAdjustmentsAreRecordedAndCannotGoNegative() throws Exception {
        String id = createProductId("Stok Testi", "10.00", null, 5);

        adjust(id, 10, "Yeni mal girişi").andExpect(status().isOk()).andExpect(jsonPath("$.stockQuantity").value(15));
        adjust(id, -4, "Fire").andExpect(status().isOk()).andExpect(jsonPath("$.stockQuantity").value(11));
        adjust(id, -12, "Çok fazla").andExpect(status().isConflict());
        adjust(id, 0, null).andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/admin/products/" + id).cookie(admin)).andExpect(jsonPath("$.stockQuantity").value(11));
        mockMvc.perform(get("/api/v1/admin/products/{id}/stock-movements", id).cookie(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(3)) // başlangıç + 2 düzeltme
                .andExpect(jsonPath("$.items[0].delta").value(-4))
                .andExpect(jsonPath("$.items[0].stockAfter").value(11))
                .andExpect(jsonPath("$.items[0].reason").value("ADMIN_ADJUSTMENT"))
                .andExpect(jsonPath("$.items[0].note").value("Fire"))
                .andExpect(jsonPath("$.items[2].reason").value("INITIAL"));
    }

    // ---------- görseller ----------

    @Test
    void acceptsJpegPngAndWebpAndStoresRealContentType() throws Exception {
        String id = createProductId("Görsel Türleri", "10.00", null, 1);

        upload(id, "a.dat", JPEG, null).andExpect(status().isCreated());
        upload(id, "b.dat", PNG, null).andExpect(status().isCreated());
        upload(id, "c.dat", WEBP, null).andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].alt").value(containsString("Görsel Türleri")));

        String json = fetchAdmin(id).getContentAsString();
        for (int i = 0; i < 3; i++) {
            String url = JsonPath.read(json, "$.images[" + i + "].url");
            String key = url.substring(InMemoryImageStorage.BASE_URL.length() + 1);
            assertThat(storage.contains(key)).isTrue();
            assertThat(storage.contentTypeOf(key)).isEqualTo(new String[] {"image/jpeg", "image/png", "image/webp"}[i]);
        }
    }

    @Test
    void rejectsFilesThatAreNotRealImagesRegardlessOfNameOrDeclaredType() throws Exception {
        String id = createProductId("Sahte Görsel", "10.00", null, 1);
        int before = storage.size();

        upload(id, "x.png", "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>".getBytes(), null)
                .andExpect(status().isUnsupportedMediaType());
        upload(id, "x.png", "düz metin".getBytes(), null).andExpect(status().isUnsupportedMediaType());
        upload(id, "x.png", "<?php echo 1;".getBytes(), null).andExpect(status().isUnsupportedMediaType());
        upload(id, "x.png", new byte[0], null).andExpect(status().isBadRequest());

        assertThat(storage.size()).isEqualTo(before);
    }

    @Test
    void rejectsOversizedUploads() throws Exception {
        String id = createProductId("Büyük Dosya", "10.00", null, 1);
        byte[] big = new byte[6 * 1024 * 1024];
        System.arraycopy(PNG, 0, big, 0, PNG.length);

        upload(id, "big.png", big, null).andExpect(status().isContentTooLarge());
    }

    @Test
    void allowsAtMostEightImages() throws Exception {
        String id = createProductId("Sınır", "10.00", null, 1);
        for (int i = 0; i < 8; i++) {
            upload(id, "i.png", PNG, null).andExpect(status().isCreated());
        }
        int before = storage.size();

        upload(id, "i.png", PNG, null).andExpect(status().isConflict());

        assertThat(storage.size()).isEqualTo(before); // reddedilen dosya depoya yazılmadı
    }

    @Test
    void reorderMakesFirstImagePrimaryAndRejectsInvalidSets() throws Exception {
        String id = createProductId("Sıralama", "10.00", null, 1);
        upload(id, "a.png", PNG, "birinci").andExpect(status().isCreated());
        upload(id, "b.png", PNG, "ikinci").andExpect(status().isCreated());
        String json = fetchAdmin(id).getContentAsString();
        String first = JsonPath.read(json, "$.images[0].id");
        String second = JsonPath.read(json, "$.images[1].id");

        reorder(id, "[\"" + second + "\",\"" + first + "\"]").andExpect(status().isOk())
                .andExpect(jsonPath("$[0].alt").value("ikinci"))
                .andExpect(jsonPath("$[0].position").value(0))
                .andExpect(jsonPath("$[1].alt").value("birinci"));
        reorder(id, "[\"" + first + "\"]").andExpect(status().isBadRequest());
        reorder(id, "[\"" + first + "\",\"" + UUID.randomUUID() + "\"]").andExpect(status().isBadRequest());
        reorder(id, "[\"" + first + "\",\"" + first + "\"]").andExpect(status().isBadRequest());
    }

    @Test
    void altTextCanBeEdited() throws Exception {
        String id = createProductId("Alt Metin", "10.00", null, 1);
        upload(id, "a.png", PNG, null).andExpect(status().isCreated());
        String imageId = JsonPath.read(fetchAdmin(id).getContentAsString(), "$.images[0].id");

        mockMvc.perform(patch("/api/v1/admin/products/{id}/images/{imageId}", id, imageId).with(csrf()).cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"alt\":\"Yeni açıklama\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].alt").value("Yeni açıklama"));
        mockMvc.perform(patch("/api/v1/admin/products/{id}/images/{imageId}", id, imageId).with(csrf()).cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"alt\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deletingImageRemovesItFromStorageAndLastImageUnpublishesProduct() throws Exception {
        String id = createPublishedProduct("Görsel Silme");
        String slug = JsonPath.read(fetchAdmin(id).getContentAsString(), "$.slug");
        String json = fetchAdmin(id).getContentAsString();
        String imageId = JsonPath.read(json, "$.images[0].id");
        String url = JsonPath.read(json, "$.images[0].url");
        String key = url.substring(InMemoryImageStorage.BASE_URL.length() + 1);
        assertThat(storage.contains(key)).isTrue();

        mockMvc.perform(delete("/api/v1/admin/products/{id}/images/{imageId}", id, imageId).with(csrf()).cookie(admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));

        assertThat(storage.contains(key)).isFalse();
        mockMvc.perform(get("/api/v1/admin/products/" + id).cookie(admin)).andExpect(jsonPath("$.status").value("DRAFT"));
        mockMvc.perform(get("/api/v1/products/" + slug)).andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/v1/admin/products/{id}/images/{imageId}", id, imageId).with(csrf()).cookie(admin))
                .andExpect(status().isNotFound());
    }

    // ---------- liste, arama, filtre ----------

    @Test
    void listSupportsSearchFiltersSortingAndPaging() throws Exception {
        String marker = "Liste" + UUID.randomUUID().toString().substring(0, 6).replace("-", "");
        create(marker + " A", "30.00", null, 0).andExpect(status().isCreated());   // stokta yok
        create(marker + " B", "10.00", null, 3).andExpect(status().isCreated());   // az stok (eşik 5)
        create(marker + " C", "20.00", null, 50).andExpect(status().isCreated());  // yeterli stok

        mockMvc.perform(get("/api/v1/admin/products").cookie(admin).param("q", marker.toUpperCase(java.util.Locale.ROOT)))
                .andExpect(jsonPath("$.totalItems").value(3));
        mockMvc.perform(get("/api/v1/admin/products").cookie(admin).param("q", marker).param("stock", "OUT"))
                .andExpect(jsonPath("$.totalItems").value(1)).andExpect(jsonPath("$.items[0].name").value(marker + " A"));
        mockMvc.perform(get("/api/v1/admin/products").cookie(admin).param("q", marker).param("stock", "LOW"))
                .andExpect(jsonPath("$.totalItems").value(1)).andExpect(jsonPath("$.items[0].name").value(marker + " B"));
        mockMvc.perform(get("/api/v1/admin/products").cookie(admin).param("q", marker).param("sort", "price-asc"))
                .andExpect(jsonPath("$.items[0].name").value(marker + " B"))
                .andExpect(jsonPath("$.items[2].name").value(marker + " A"));
        mockMvc.perform(get("/api/v1/admin/products").cookie(admin).param("q", marker).param("status", "ACTIVE"))
                .andExpect(jsonPath("$.totalItems").value(0));
        mockMvc.perform(get("/api/v1/admin/products").cookie(admin).param("q", marker).param("size", "2").param("page", "1"))
                .andExpect(jsonPath("$.items.length()").value(1)).andExpect(jsonPath("$.totalPages").value(2));
        mockMvc.perform(get("/api/v1/admin/products").cookie(admin).param("q", "%"))
                .andExpect(jsonPath("$.totalItems").value(0));
    }

    @Test
    void listFindsProductsBySku() throws Exception {
        String sku = "FIND-" + UUID.randomUUID().toString().substring(0, 8);
        postProduct(productJson("Sku Arama", "10.00", null, sku, null, 1)).andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/admin/products").cookie(admin).param("q", sku.toLowerCase(java.util.Locale.ROOT)))
                .andExpect(jsonPath("$.totalItems").value(1)).andExpect(jsonPath("$.items[0].sku").value(sku));
    }

    // ---------- yardımcılar ----------

    private ResultActions create(String name, String price, String compareAt, int stock) throws Exception {
        return postProduct(productJson(name, price, compareAt, null, null, stock));
    }

    private ResultActions postProduct(String json) throws Exception {
        return mockMvc.perform(post("/api/v1/admin/products").with(csrf()).cookie(admin)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private String createProductId(String name, String price, String compareAt, int stock) throws Exception {
        String body = create(name, price, compareAt, stock).andExpect(status().isCreated()).andReturn()
                .getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private String createPublishedProduct(String name) throws Exception {
        String id = createProductId(name, "100.00", null, 10);
        upload(id, "a.png", PNG, null).andExpect(status().isCreated());
        changeStatus(id, "ACTIVE").andExpect(status().isOk());
        return id;
    }

    private org.springframework.mock.web.MockHttpServletResponse fetchAdmin(String id) throws Exception {
        return mockMvc.perform(get("/api/v1/admin/products/" + id).cookie(admin)).andReturn().getResponse();
    }

    private ResultActions changeStatus(String id, String status) throws Exception {
        return mockMvc.perform(patch("/api/v1/admin/products/{id}/status", id).with(csrf()).cookie(admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"" + status + "\"}"));
    }

    private ResultActions adjust(String id, int delta, String note) throws Exception {
        String noteJson = note == null ? "" : ",\"note\":\"" + note + "\"";
        return mockMvc.perform(post("/api/v1/admin/products/{id}/stock-adjustments", id).with(csrf()).cookie(admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"delta\":" + delta + noteJson + "}"));
    }

    private ResultActions upload(String id, String fileName, byte[] content, String alt) throws Exception {
        var request = multipart("/api/v1/admin/products/{id}/images", id)
                .file(new MockMultipartFile("file", fileName, "image/png", content)).with(csrf()).cookie(admin);
        if (alt != null) {
            request.param("alt", alt);
        }
        return mockMvc.perform(request);
    }

    private ResultActions reorder(String id, String idsJson) throws Exception {
        return mockMvc.perform(put("/api/v1/admin/products/{id}/images/order", id).with(csrf()).cookie(admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"imageIds\":" + idsJson + "}"));
    }

    private static String productJson(String name, String price, String compareAt) {
        return productJson(name, price, compareAt, null, null, 1);
    }

    private static String productJson(String name, String price, String compareAt, String sku, String slug,
                                      int initialStock) {
        return """
                {"name":"%s","category":"naturel-sizma","volume":"750 ml","price":%s,%s%s%s
                 "shortDescription":"Kısa açıklama","description":"Uzun açıklama","highlights":["Soğuk sıkım"],
                 "featured":false,"lowStockThreshold":5,"initialStock":%d}"""
                .formatted(name, price,
                        compareAt == null ? "" : "\"compareAtPrice\":" + compareAt + ",",
                        sku == null ? "" : "\"sku\":\"" + sku + "\",",
                        slug == null ? "" : "\"slug\":\"" + slug + "\",", initialStock);
    }
}
