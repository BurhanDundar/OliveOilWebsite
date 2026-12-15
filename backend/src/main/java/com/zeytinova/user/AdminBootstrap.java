package com.zeytinova.user;

import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sistemde hiç yönetici yokken, ortam değişkenleriyle (ADMIN_EMAIL / ADMIN_PASSWORD) verilen hesabı yönetici yapar:
 * hesap yoksa oluşturulur, varsa yetkisi yükseltilir. Yönetici bir kez oluştuktan sonra hiçbir şey yapmaz.
 * Sunucu ortam değişkenlerine erişimi olan kişi güvenilirdir; herkese açık bir yönetici oluşturma ucu yoktur.
 */
@Component
@EnableConfigurationProperties(AdminBootstrapProperties.class)
class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
    private static final int MIN_PASSWORD_LENGTH = 10;
    private static final int MAX_PASSWORD_LENGTH = 72; // BCrypt sınırı
    private static final String DEFAULT_ADMIN_NAME = "Yönetici";

    private final AdminBootstrapProperties properties;
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    AdminBootstrap(AdminBootstrapProperties properties, UserRepository users, PasswordEncoder passwordEncoder,
                   Clock clock) {
        this.properties = properties;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!properties.isConfigured()) {
            return;
        }
        if (users.existsByRole(Role.ADMIN)) {
            log.info("ADMIN_EMAIL/ADMIN_PASSWORD verildi ancak sistemde zaten bir yönetici var; bu değerler yok sayıldı.");
            return;
        }
        String password = properties.password();
        if (password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            throw new IllegalStateException(
                    "ADMIN_PASSWORD %d-%d karakter arasında olmalıdır.".formatted(MIN_PASSWORD_LENGTH, MAX_PASSWORD_LENGTH));
        }

        String email = properties.email().strip().toLowerCase();
        users.findByEmail(email).ifPresentOrElse(
                existing -> {
                    existing.changeRole(Role.ADMIN);
                    existing.enable();
                    log.warn("Mevcut hesap yönetici yapıldı: {}", email);
                },
                () -> {
                    users.save(User.createAdmin(email, DEFAULT_ADMIN_NAME, passwordEncoder.encode(password), clock.instant()));
                    log.warn("İlk yönetici hesabı oluşturuldu: {}", email);
                });
    }
}
