package com.zeytinova.auth;

import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Süresi dolmuş refresh token satırlarını düzenli siler; tablo sınırsız büyümez.
 * İptal edilmiş ama süresi dolmamış satırlara dokunulmaz: yeniden kullanım tespiti için gereklidir.
 * Birden fazla instance çalışırsa iş tekrarlanır ancak silme idempotent olduğundan zararsızdır.
 */
@Component
class RefreshTokenCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenCleanupJob.class);

    private final RefreshTokenRepository refreshTokens;
    private final Clock clock;

    RefreshTokenCleanupJob(RefreshTokenRepository refreshTokens, Clock clock) {
        this.refreshTokens = refreshTokens;
        this.clock = clock;
    }

    @Scheduled(cron = "${app.maintenance.token-cleanup-cron:0 30 3 * * *}")
    @Transactional
    int purgeExpired() {
        int deleted = refreshTokens.deleteExpired(clock.instant());
        if (deleted > 0) {
            log.info("Süresi dolmuş {} refresh token silindi", deleted);
        }
        return deleted;
    }
}
