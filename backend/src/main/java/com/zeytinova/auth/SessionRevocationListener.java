package com.zeytinova.auth;

import com.zeytinova.user.UserDeactivatedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class SessionRevocationListener {

    private final RefreshTokenService refreshTokens;

    SessionRevocationListener(RefreshTokenService refreshTokens) {
        this.refreshTokens = refreshTokens;
    }

    /** Yayınlayanın transaction'ında çalışır: hesap kapanırsa oturumlar da kapanır, ikisi birlikte kalıcı olur. */
    @EventListener
    void onUserDeactivated(UserDeactivatedEvent event) {
        refreshTokens.endAllSessions(event.userId());
    }
}
