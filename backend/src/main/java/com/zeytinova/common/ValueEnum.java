package com.zeytinova.common;

import java.util.Arrays;

/** API ve veritabanında kullanılan okunabilir değeri (ör. "naturel-sizma") olan enum'lar için ortak sözleşme. */
public interface ValueEnum {

    String value();

    static <E extends Enum<E> & ValueEnum> E fromValue(Class<E> type, String value) {
        return Arrays.stream(type.getEnumConstants())
                .filter(constant -> constant.value().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Geçersiz %s değeri: %s".formatted(type.getSimpleName(), value)));
    }
}
