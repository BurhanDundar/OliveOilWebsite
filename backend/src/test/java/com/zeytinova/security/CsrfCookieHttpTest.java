package com.zeytinova.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.zeytinova.TestcontainersConfiguration;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;

/** Çerez ve başlık davranışları gerçek bir HTTP sunucusuna karşı doğrulanır (MockMvc bunları birebir yansıtmaz). */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class CsrfCookieHttpTest {

    private final HttpClient client = HttpClient.newHttpClient();

    @Value("${local.server.port}")
    private int port;

    @Test
    void everyResponseCarriesScriptReadableCsrfCookieAndSecurityHeaders() throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder(uri("/api/v1/products")).GET().build());

        assertThat(response.headers().allValues("Set-Cookie"))
                .anySatisfy(cookie -> assertThat(cookie).startsWith("XSRF-TOKEN=").doesNotContain("HttpOnly"));
        assertThat(response.headers().firstValue("X-Content-Type-Options")).hasValue("nosniff");
        assertThat(response.headers().firstValue("X-Frame-Options")).isPresent();
    }

    @Test
    void postWithoutCsrfTokenIsForbidden() throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder(uri("/api/v1/auth/login"))
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString("{\"email\":\"a@b.com\",\"password\":\"x\"}"))
                .build());

        assertThat(response.statusCode()).isEqualTo(403);
    }

    /** MockMvc'nin csrf() yardımcısı filtre zincirini kalıcı değiştirdiği için bu kontrol gerçek HTTP ile yapılır. */
    @Test
    void authenticatedWriteNeedsMatchingCsrfHeader() throws Exception {
        String csrfToken = cookieValue(send(HttpRequest.newBuilder(uri("/api/v1/products")).GET().build()), "XSRF-TOKEN");
        String register = "{\"email\":\"csrf-%s@example.com\",\"fullName\":\"Csrf Test\",\"password\":\"correct-horse-battery\"}"
                .formatted(java.util.UUID.randomUUID());
        HttpResponse<String> registered = send(jsonPost("/api/v1/auth/register", register, csrfToken, csrfToken));
        assertThat(registered.statusCode()).isEqualTo(201);
        String cookies = "XSRF-TOKEN=" + csrfToken + "; access_token=" + cookieValue(registered, "access_token");
        String item = "{\"productId\":\"ad230e64-e87c-59d0-9592-08ac52e06c81\",\"quantity\":1}";

        assertThat(send(jsonPost("/api/v1/cart/items", item, cookies, null)).statusCode()).isEqualTo(403);
        assertThat(send(jsonPost("/api/v1/cart/items", item, cookies, "wrong-token")).statusCode()).isEqualTo(403);
        assertThat(send(jsonPost("/api/v1/cart/items", item, cookies, csrfToken)).statusCode()).isEqualTo(200);
    }

    private HttpRequest jsonPost(String path, String body, String cookies, String csrfHeader) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/json")
                .header("Cookie", cookies.contains("=") ? cookies : "XSRF-TOKEN=" + cookies)
                .POST(BodyPublishers.ofString(body));
        if (csrfHeader != null) {
            builder.header("X-XSRF-TOKEN", csrfHeader);
        }
        return builder.build();
    }

    private static String cookieValue(HttpResponse<?> response, String name) {
        return response.headers().allValues("Set-Cookie").stream()
                .filter(header -> header.startsWith(name + "="))
                .map(header -> header.substring(name.length() + 1, header.indexOf(';')))
                .findFirst()
                .orElseThrow();
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        return client.send(request, BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }
}
