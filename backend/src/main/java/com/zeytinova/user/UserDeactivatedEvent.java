package com.zeytinova.user;

import java.util.UUID;

/** Hesap devre dışı bırakıldığında yayınlanır; oturum modülü bu kullanıcının oturumlarını kapatır. */
public record UserDeactivatedEvent(UUID userId) {
}
