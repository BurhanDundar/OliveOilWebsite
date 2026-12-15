package com.zeytinova.common.persistence;

import java.util.Locale;

/** Kullanıcı girdisinden güvenli bir "içerir" LIKE deseni üretir (% ve _ joker sayılmaz). */
public final class LikePattern {

    public static final char ESCAPE = '\\';

    private LikePattern() {
    }

    /** Küçük harfe çevrilmiş girdiyi %...% desenine sarar; karşılaştırılan sütun da lower() ile verilmelidir. */
    public static String contains(String input) {
        String escaped = input.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
