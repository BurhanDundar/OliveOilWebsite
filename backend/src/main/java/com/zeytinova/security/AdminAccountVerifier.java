package com.zeytinova.security;

import java.util.UUID;

/** Token'daki rolün (en fazla 15 dk eski olabilir) yanında, yönetici yetkisini veritabanındaki güncel haliyle doğrular. */
public interface AdminAccountVerifier {

    boolean isActiveAdmin(UUID userId);
}
