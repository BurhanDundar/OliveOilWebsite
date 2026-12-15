package com.zeytinova.user;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.zeytinova.TestcontainersConfiguration;
import com.zeytinova.support.TestUsers;
import com.zeytinova.support.TestUsers.Account;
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
class AdminUserApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TestUsers users;
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void adminEndpointsRejectAnonymousAndRegularUsers() throws Exception {
        mockMvc.perform(get("/api/v1/admin/users")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/users").cookie(users.newSession())).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/audit-logs").cookie(users.newSession())).andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/v1/admin/users/" + UUID.randomUUID()).with(csrf()).cookie(users.newSession())
                .contentType(MediaType.APPLICATION_JSON).content("{\"enabled\":false}")).andExpect(status().isForbidden());
    }

    @Test
    void adminCanSearchUsersWithFiltersAndPaging() throws Exception {
        Cookie admin = users.newAdmin().accessToken();
        String marker = "searchmark" + UUID.randomUUID().toString().substring(0, 8);
        for (int i = 0; i < 3; i++) {
            users.newAccount(marker + i + "@example.com", "Aranan Kişi " + i);
        }

        mockMvc.perform(get("/api/v1/admin/users").cookie(admin).param("q", marker.toUpperCase()).param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].passwordHash").doesNotExist());
        mockMvc.perform(get("/api/v1/admin/users").cookie(admin).param("q", marker).param("role", "ADMIN"))
                .andExpect(jsonPath("$.totalItems").value(0));
    }

    @Test
    void searchTreatsWildcardCharactersLiterally() throws Exception {
        Cookie admin = users.newAdmin().accessToken();
        users.newAccount();

        mockMvc.perform(get("/api/v1/admin/users").cookie(admin).param("q", "%"))
                .andExpect(jsonPath("$.totalItems").value(0));
        mockMvc.perform(get("/api/v1/admin/users").cookie(admin).param("q", "_"))
                .andExpect(jsonPath("$.totalItems").value(0));
    }

    @Test
    void demotedAdminLosesAccessEvenWithStillValidToken() throws Exception {
        Account admin = users.newAdmin();
        mockMvc.perform(get("/api/v1/admin/users").cookie(admin.accessToken())).andExpect(status().isOk());

        jdbc.update("UPDATE users SET role = 'USER' WHERE id = ?", admin.id());

        mockMvc.perform(get("/api/v1/admin/users").cookie(admin.accessToken())).andExpect(status().isForbidden());
    }

    @Test
    void disabledAdminLosesAccessImmediately() throws Exception {
        Account admin = users.newAdmin();
        jdbc.update("UPDATE users SET enabled = false WHERE id = ?", admin.id());

        mockMvc.perform(get("/api/v1/admin/users").cookie(admin.accessToken())).andExpect(status().isForbidden());
    }

    @Test
    void disablingUserBlocksLoginRefreshAndMeAndEnablingRestoresAccess() throws Exception {
        Cookie admin = users.newAdmin().accessToken();
        Account victim = users.newAccount();

        update(admin, victim.id(), "{\"enabled\":false}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.enabled").value(false));

        mockMvc.perform(post("/api/v1/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(victim.email(), TestUsers.PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("E-posta veya şifre hatalı."));
        mockMvc.perform(post("/api/v1/auth/refresh").with(csrf()).cookie(victim.refreshToken()))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/auth/me").cookie(victim.accessToken())).andExpect(status().isUnauthorized());

        update(admin, victim.id(), "{\"enabled\":true}").andExpect(status().isOk());
        users.login(victim.email());
    }

    @Test
    void adminCannotChangeOwnAccount() throws Exception {
        Account admin = users.newAdmin();

        update(admin.accessToken(), admin.id(), "{\"enabled\":false}").andExpect(status().isConflict());
        update(admin.accessToken(), admin.id(), "{\"role\":\"USER\"}").andExpect(status().isConflict());
    }

    @Test
    void roleChangeTakesEffectOnNextLogin() throws Exception {
        Cookie admin = users.newAdmin().accessToken();
        Account promoted = users.newAccount();
        mockMvc.perform(get("/api/v1/admin/users").cookie(promoted.accessToken())).andExpect(status().isForbidden());

        update(admin, promoted.id(), "{\"role\":\"ADMIN\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"));

        mockMvc.perform(get("/api/v1/admin/users").cookie(users.login(promoted.email()).accessToken()))
                .andExpect(status().isOk());
    }

    @Test
    void invalidUpdatesAreRejected() throws Exception {
        Cookie admin = users.newAdmin().accessToken();
        Account target = users.newAccount();

        update(admin, target.id(), "{}").andExpect(status().isBadRequest());
        update(admin, target.id(), "{\"role\":\"SUPERUSER\"}").andExpect(status().isBadRequest());
        update(admin, UUID.randomUUID(), "{\"enabled\":false}").andExpect(status().isNotFound());
    }

    @Test
    void adminActionsAreAuditedAndFilterable() throws Exception {
        Account admin = users.newAdmin();
        Account target = users.newAccount();
        update(admin.accessToken(), target.id(), "{\"enabled\":false,\"role\":\"ADMIN\"}").andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/admin/audit-logs").cookie(admin.accessToken())
                        .param("action", "USER_ROLE_CHANGED").param("entityType", "USER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].actorEmail").value(admin.email()))
                .andExpect(jsonPath("$.items[0].entityId").value(target.id().toString()))
                .andExpect(jsonPath("$.items[0].details").value(org.hamcrest.Matchers.containsString("USER → ADMIN")));
        mockMvc.perform(get("/api/v1/admin/audit-logs").cookie(admin.accessToken()).param("action", "USER_DISABLED"))
                .andExpect(jsonPath("$.items[0].entityId").value(target.id().toString()));
    }

    private ResultActions update(Cookie admin, UUID targetId, String body) throws Exception {
        return mockMvc.perform(patch("/api/v1/admin/users/" + targetId).with(csrf()).cookie(admin)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
