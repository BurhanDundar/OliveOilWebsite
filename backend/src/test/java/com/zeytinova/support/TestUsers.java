package com.zeytinova.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import jakarta.servlet.http.Cookie;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Testlerde yeni bir kullanıcı kaydedip oturum (access token) çerezini döner. */
@TestComponent
public class TestUsers {

    private static final String PASSWORD = "correct-horse-battery";

    private final MockMvc mockMvc;

    @Autowired
    TestUsers(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    public Cookie newSession() throws Exception {
        String body = "{\"email\":\"user-%s@example.com\",\"fullName\":\"Test Kullanıcı\",\"password\":\"%s\"}"
                .formatted(UUID.randomUUID(), PASSWORD);
        return mockMvc.perform(post("/api/v1/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getResponse().getCookie("access_token");
    }
}
