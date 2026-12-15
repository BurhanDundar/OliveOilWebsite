package com.zeytinova.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

class AdminBootstrapTest {

    private static final String PASSWORD = "a-long-enough-password";

    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);

    private AdminBootstrap bootstrap(String email, String password) {
        when(encoder.encode(any())).thenReturn("hashed");
        return new AdminBootstrap(new AdminBootstrapProperties(email, password), users, encoder, Clock.systemUTC());
    }

    @Test
    void doesNothingWhenNotConfigured() {
        bootstrap("", "").run(null);
        bootstrap(null, null).run(null);

        verify(users, never()).save(any());
    }

    @Test
    void doesNothingWhenAnAdminAlreadyExists() {
        when(users.existsByRole(Role.ADMIN)).thenReturn(true);

        bootstrap("boss@example.com", PASSWORD).run(null);

        verify(users, never()).save(any());
        verify(users, never()).findByEmail(any());
    }

    @Test
    void createsNormalizedAdminWithHashedPasswordWhenMissing() {
        when(users.findByEmail("boss@example.com")).thenReturn(Optional.empty());

        bootstrap("  Boss@Example.com ", PASSWORD).run(null);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertThat(saved.getValue().getRole()).isEqualTo(Role.ADMIN);
        assertThat(saved.getValue().getEmail()).isEqualTo("boss@example.com");
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("hashed");
    }

    @Test
    void promotesAndEnablesExistingAccountWithoutChangingItsPassword() {
        User existing = User.register("boss@example.com", "Boss", "old-hash", Clock.systemUTC().instant());
        existing.disable();
        when(users.findByEmail("boss@example.com")).thenReturn(Optional.of(existing));

        bootstrap("boss@example.com", PASSWORD).run(null);

        assertThat(existing.getRole()).isEqualTo(Role.ADMIN);
        assertThat(existing.isEnabled()).isTrue();
        assertThat(existing.getPasswordHash()).isEqualTo("old-hash");
    }

    @Test
    void refusesWeakPassword() {
        assertThatThrownBy(() -> bootstrap("boss@example.com", "short").run(null))
                .isInstanceOf(IllegalStateException.class);
    }
}
