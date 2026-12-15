package com.zeytinova.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Testlerde yeni bir kullanıcı (ya da yönetici) kaydedip oturum çerezlerini döner. */
@TestComponent
public class TestUsers {

    public static final String PASSWORD = "correct-horse-battery";

    /** Kayıtlı bir hesap ve o anki oturum çerezleri. */
    public record Account(UUID id, String email, Cookie accessToken, Cookie refreshToken) {
    }

    private final MockMvc mockMvc;
    private final JdbcTemplate jdbc;

    @Autowired
    TestUsers(MockMvc mockMvc, JdbcTemplate jdbc) {
        this.mockMvc = mockMvc;
        this.jdbc = jdbc;
    }

    public Cookie newSession() throws Exception {
        return newAccount().accessToken();
    }

    public Account newAccount() throws Exception {
        return newAccount("user-" + UUID.randomUUID() + "@example.com", "Test Kullanıcı");
    }

    public Account newAccount(String email, String fullName) throws Exception {
        String body = "{\"email\":\"%s\",\"fullName\":\"%s\",\"password\":\"%s\"}".formatted(email, fullName, PASSWORD);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body)).andReturn();
        return toAccount(result, email);
    }

    /** Hesabı veritabanında yönetici yapar ve yeni rolü taşıyan token için tekrar giriş yapar. */
    public Account newAdmin() throws Exception {
        Account account = newAccount();
        jdbc.update("UPDATE users SET role = 'ADMIN' WHERE id = ?", account.id());
        return login(account.email());
    }

    public Account login(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD))).andReturn();
        return toAccount(result, email);
    }

    private Account toAccount(MvcResult result, String email) throws Exception {
        String id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return new Account(UUID.fromString(id), email,
                result.getResponse().getCookie("access_token"), result.getResponse().getCookie("refresh_token"));
    }
}
