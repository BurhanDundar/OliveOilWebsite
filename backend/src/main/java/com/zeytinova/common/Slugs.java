package com.zeytinova.common;

import java.text.Normalizer;
import java.util.Locale;

/** Başlıktan URL dostu, ASCII bir slug üretir (Türkçe karakterler dönüştürülür). */
public final class Slugs {

    private Slugs() {
    }

    public static String from(String text) {
        String ascii = text
                .replace('ı', 'i').replace('İ', 'i')
                .replace('ş', 's').replace('Ş', 's')
                .replace('ğ', 'g').replace('Ğ', 'g')
                .replace('ü', 'u').replace('Ü', 'u')
                .replace('ö', 'o').replace('Ö', 'o')
                .replace('ç', 'c').replace('Ç', 'c');
        String normalized = Normalizer.normalize(ascii, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return normalized.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+|-+$)", "");
    }
}
