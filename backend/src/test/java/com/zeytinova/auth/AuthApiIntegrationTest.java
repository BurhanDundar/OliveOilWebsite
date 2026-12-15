package com.zeytinova.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.zeytinova.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthApiIntegrationTest {

    private static final String PASSWORD = "correct-horse-battery";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerCreatesUserAndSetsHttpOnlySessionCookies() throws Exception {
        String email = uniqueEmail();

        MvcResult result = register(email, PASSWORD)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(cookie().httpOnly("access_token", true))
                .andExpect(cookie().httpOnly("refresh_token", true))
                .andExpect(cookie().path("refresh_token", "/api/v1/auth"))
                .andReturn();

        assertThat(result.getResponse().getHeaders("Set-Cookie"))
                .allSatisfy(header -> assertThat(header).contains("SameSite=Lax"));
    }

    @Test
    void meReturnsCurrentUserForValidSession() throws Exception {
        String email = uniqueEmail();
        Cookie accessToken = register(email, PASSWORD).andReturn().getResponse().getCookie("access_token");

        mockMvc.perform(get("/api/v1/auth/me").cookie(accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    void meRejectsRequestsWithoutSession() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void meRejectsTamperedToken() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me").cookie(new Cookie("access_token", "aaa.bbb.ccc")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerRejectsDuplicateEmailCaseInsensitively() throws Exception {
        String email = uniqueEmail();
        register(email, PASSWORD).andExpect(status().isCreated());

        register(email.toUpperCase(), PASSWORD).andExpect(status().isConflict());
    }

    @Test
    void registerReportsFieldValidationErrors() throws Exception {
        register("not-an-email", "short")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void loginSucceedsWithCorrectCredentials() throws Exception {
        String email = uniqueEmail();
        register(email, PASSWORD).andExpect(status().isCreated());

        login(email, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(cookie().exists("access_token"))
                .andExpect(cookie().exists("refresh_token"));
    }

    @Test
    void loginGivesIdenticalErrorForWrongPasswordAndUnknownEmail() throws Exception {
        String email = uniqueEmail();
        register(email, PASSWORD).andExpect(status().isCreated());

        String wrongPassword = login(email, "wrong-password-1").andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();
        String unknownEmail = login(uniqueEmail(), "wrong-password-1").andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        assertThat(wrongPassword).isEqualTo(unknownEmail);
    }

    @Test
    void accountIsLockedAfterRepeatedFailures() throws Exception {
        String email = uniqueEmail();
        register(email, PASSWORD).andExpect(status().isCreated());

        for (int attempt = 0; attempt < 5; attempt++) {
            login(email, "wrong-password-1").andExpect(status().isUnauthorized());
        }

        login(email, PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void refreshRotatesTokenAndRevokesWholeFamilyOnReuse() throws Exception {
        Cookie firstRefresh = register(uniqueEmail(), PASSWORD).andReturn().getResponse().getCookie("refresh_token");

        Cookie secondRefresh = refresh(firstRefresh).andExpect(status().isOk())
                .andReturn().getResponse().getCookie("refresh_token");
        assertThat(secondRefresh.getValue()).isNotEqualTo(firstRefresh.getValue());

        // Kullanılmış token tekrar gelirse çalınma şüphesiyle tüm zincir iptal edilir.
        refresh(firstRefresh).andExpect(status().isUnauthorized());
        refresh(secondRefresh).andExpect(status().isUnauthorized());
    }

    @Test
    void refreshRejectsMissingToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/refresh").with(csrf())).andExpect(status().isUnauthorized());
    }

    @Test
    void logoutRevokesRefreshTokenAndClearsCookies() throws Exception {
        Cookie refreshToken = register(uniqueEmail(), PASSWORD).andReturn().getResponse().getCookie("refresh_token");

        mockMvc.perform(post("/api/v1/auth/logout").with(csrf()).cookie(refreshToken))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("access_token", 0))
                .andExpect(cookie().maxAge("refresh_token", 0));

        refresh(refreshToken).andExpect(status().isUnauthorized());
    }

    @Test
    void stateChangingRequestsWithoutCsrfTokenAreRejected() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"a@b.com\",\"password\":\"x\"}"))
                .andExpect(status().isForbidden());
    }

    private ResultActions register(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","fullName":"Test Kullanıcı","password":"%s"}""".formatted(email, password)));
    }

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","password":"%s"}""".formatted(email, password)));
    }

    private ResultActions refresh(Cookie refreshToken) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/refresh").with(csrf()).cookie(refreshToken));
    }

    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }
}
