package com.zeytinova.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.zeytinova.TestcontainersConfiguration;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class RefreshTokenCleanupJobTest {

    @Autowired
    private RefreshTokenCleanupJob job;
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void deletesOnlyExpiredTokensAndKeepsRevokedButUnexpiredOnes() {
        UUID userId = insertUser();
        String expired = insertToken(userId, Instant.now().minus(Duration.ofDays(1)), null);
        String valid = insertToken(userId, Instant.now().plus(Duration.ofDays(1)), null);
        String revokedButUnexpired = insertToken(userId, Instant.now().plus(Duration.ofDays(1)), Instant.now());

        assertThat(job.purgeExpired()).isGreaterThanOrEqualTo(1);

        assertThat(exists(expired)).isFalse();
        assertThat(exists(valid)).isTrue();
        assertThat(exists(revokedButUnexpired)).isTrue();
    }

    private UUID insertUser() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO users (id, email, password_hash, full_name, role) VALUES (?, ?, 'x', 'Test', 'USER')",
                id, "cleanup-" + id + "@example.com");
        return id;
    }

    private String insertToken(UUID userId, Instant expiresAt, Instant revokedAt) {
        String hash = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        jdbc.update("INSERT INTO refresh_tokens (id, user_id, family_id, token_hash, expires_at, revoked_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), userId, UUID.randomUUID(), hash,
                java.sql.Timestamp.from(expiresAt), revokedAt == null ? null : java.sql.Timestamp.from(revokedAt));
        return hash;
    }

    private boolean exists(String hash) {
        return jdbc.queryForObject("SELECT count(*) FROM refresh_tokens WHERE token_hash = ?", Integer.class, hash) == 1;
    }
}
