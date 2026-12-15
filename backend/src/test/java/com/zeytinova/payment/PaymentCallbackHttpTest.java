package com.zeytinova.payment;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import com.zeytinova.TestcontainersConfiguration;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Ödeme callback'i sağlayıcının alan adından, çerezsiz ve CSRF belirteçsiz bir form POST'u olarak gelir.
 * Bu davranış (CSRF/CORS'un yalnızca bu yolda atlanması) gerçek HTTP ile doğrulanır; MockMvc bunu birebir yansıtmaz.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class PaymentCallbackHttpTest {

    private static final String PRODUCT_ID = "ad230e64-e87c-59d0-9592-08ac52e06c81";

    private final HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();

    @Value("${local.server.port}")
    private int port;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private PaymentProvider provider;

    @Test
    void foreignFormPostWithoutCsrfOrCookiesCompletesThePaymentAndRedirectsTheBrowser() throws Exception {
        jdbc.update("UPDATE products SET status = 'ACTIVE', stock_quantity = 50 WHERE id = ?::uuid", PRODUCT_ID);
        Session customer = register();
        customer.postJson("/api/v1/cart/items", "{\"productId\":\"%s\",\"quantity\":1}".formatted(PRODUCT_ID));
        String orderId = JsonPath.read(customer.postJson("/api/v1/orders", """
                {"shippingAddress":{"fullName":"Şerife Türksever","phone":"0532 123 45 67","city":"İzmir",
                "district":"Urla","addressLine":"Zeytin Sokak No: 5 Daire: 2","postalCode":"35430"}}""").body(), "$.id");
        String redirectUrl = JsonPath.read(customer.postJson("/api/v1/orders/" + orderId + "/payments", "").body(), "$.redirectUrl");
        String token = redirectUrl.substring(redirectUrl.indexOf("token=") + 6);
        ((FakePaymentProvider) provider).recordChoice(token, true);

        // Sağlayıcının tarayıcısı: başka bir Origin, çerez yok, CSRF başlığı yok.
        HttpResponse<String> response = client.send(HttpRequest.newBuilder(uri("/api/v1/payments/callback"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Origin", "https://sandbox-api.iyzipay.com")
                .POST(BodyPublishers.ofString("token=" + token)).build(), BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(303);
        assertThat(response.headers().firstValue("Location").orElseThrow())
                .isEqualTo("http://localhost:5173/siparisler/" + orderId + "?odeme=basarili");
        assertThat(jdbc.queryForObject("SELECT status FROM orders WHERE id = ?::uuid", String.class, orderId)).isEqualTo("PAID");
    }

    @Test
    void unknownTokenChangesNothingAndStillRedirects() throws Exception {
        HttpResponse<String> response = client.send(HttpRequest.newBuilder(uri("/api/v1/payments/callback"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(BodyPublishers.ofString("token=uydurma")).build(), BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(303);
        assertThat(response.headers().firstValue("Location").orElseThrow()).isEqualTo("http://localhost:5173/hesabim");
    }

    @Test
    void csrfProtectionStaysOnForEveryOtherPaymentEndpoint() throws Exception {
        HttpResponse<String> response = client.send(HttpRequest.newBuilder(uri("/api/v1/payments/fake/x/complete"))
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString("{\"success\":true}")).build(), BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(403);
    }

    private Session register() throws Exception {
        String csrf = cookieValue(client.send(HttpRequest.newBuilder(uri("/api/v1/products")).GET().build(), BodyHandlers.ofString()), "XSRF-TOKEN");
        Session anonymous = new Session(csrf, null);
        HttpResponse<String> registered = anonymous.postJson("/api/v1/auth/register",
                "{\"email\":\"cb-%s@example.com\",\"fullName\":\"Callback Test\",\"password\":\"correct-horse-battery\"}"
                        .formatted(UUID.randomUUID()));
        assertThat(registered.statusCode()).isEqualTo(201);
        return new Session(csrf, cookieValue(registered, "access_token"));
    }

    private class Session {
        private final String csrf;
        private final String accessToken;

        Session(String csrf, String accessToken) {
            this.csrf = csrf;
            this.accessToken = accessToken;
        }

        HttpResponse<String> postJson(String path, String body) throws Exception {
            String cookies = "XSRF-TOKEN=" + csrf + (accessToken == null ? "" : "; access_token=" + accessToken);
            return client.send(HttpRequest.newBuilder(uri(path))
                    .header("Content-Type", "application/json").header("Cookie", cookies).header("X-XSRF-TOKEN", csrf)
                    .POST(BodyPublishers.ofString(body)).build(), BodyHandlers.ofString());
        }
    }

    private static String cookieValue(HttpResponse<?> response, String name) {
        return response.headers().allValues("Set-Cookie").stream()
                .filter(header -> header.startsWith(name + "="))
                .map(header -> header.substring(name.length() + 1, header.indexOf(';')))
                .findFirst().orElseThrow();
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }
}
