package com.zeytinova.auth;

import com.zeytinova.security.SecurityProperties;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Refresh token yaşam döngüsü: üretim, rotasyon ve iptal.
 * Her kullanımda token yenilenir; iptal edilmiş bir token tekrar gelirse (çalınma şüphesi) tüm oturum zinciri iptal edilir.
 */
@Service
class RefreshTokenService {

    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenRepository repository;
    private final SecurityProperties properties;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();

    RefreshTokenService(RefreshTokenRepository repository, SecurityProperties properties, Clock clock) {
        this.repository = repository;
        this.properties = properties;
        this.clock = clock;
    }

    /** Yeni bir oturum zinciri başlatır ve istemciye verilecek ham token'ı döner. */
    @Transactional
    String startSession(UUID userId) {
        return create(userId, UUID.randomUUID());
    }

    /** Geçerli token'ı iptal edip aynı zincirde yenisini üretir. */
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class) // zincir iptali hata fırlatılsa da kalıcı olmalı
    Rotation rotate(String rawToken) {
        RefreshToken current = findByRawToken(rawToken).orElseThrow(InvalidRefreshTokenException::new);
        Instant now = clock.instant();

        if (current.isRevoked()) {
            repository.revokeFamily(current.getFamilyId(), now);
            throw new InvalidRefreshTokenException();
        }
        if (current.isExpired(now)) {
            throw new InvalidRefreshTokenException();
        }
        current.revoke(now);
        return new Rotation(current.getUserId(), create(current.getUserId(), current.getFamilyId()));
    }

    /** Çıkışta token'ın ait olduğu tüm oturum zincirini iptal eder; bilinmeyen token sessizce yok sayılır. */
    @Transactional
    void endSession(String rawToken) {
        findByRawToken(rawToken).ifPresent(token -> repository.revokeFamily(token.getFamilyId(), clock.instant()));
    }

    /** Kullanıcının tüm cihazlardaki oturumlarını kapatır (ör. hesap devre dışı bırakıldığında). */
    @Transactional
    void endAllSessions(UUID userId) {
        repository.revokeAllForUser(userId, clock.instant());
    }

    private String create(UUID userId, UUID familyId) {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        Instant now = clock.instant();
        repository.save(new RefreshToken(userId, familyId, TokenHasher.sha256(rawToken), now,
                now.plus(properties.refreshTokenTtl())));
        return rawToken;
    }

    private Optional<RefreshToken> findByRawToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return Optional.empty();
        }
        return repository.findByTokenHash(TokenHasher.sha256(rawToken));
    }

    record Rotation(UUID userId, String newRawToken) {
    }
}
