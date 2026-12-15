package com.zeytinova.common;

import java.time.ZoneId;

/** "Bugün", "bu hafta" gibi iş günü kavramları mağazanın saat dilimine göre hesaplanır. */
public final class BusinessTime {

    public static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");

    private BusinessTime() {
    }
}
