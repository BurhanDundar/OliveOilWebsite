package com.zeytinova.common.persistence;

import com.zeytinova.common.ValueEnum;
import jakarta.persistence.AttributeConverter;

/** {@link ValueEnum} enum'larını veritabanında okunabilir değeriyle saklar. */
public abstract class ValueEnumConverter<E extends Enum<E> & ValueEnum> implements AttributeConverter<E, String> {

    private final Class<E> enumType;

    protected ValueEnumConverter(Class<E> enumType) {
        this.enumType = enumType;
    }

    @Override
    public String convertToDatabaseColumn(E attribute) {
        return attribute == null ? null : attribute.value();
    }

    @Override
    public E convertToEntityAttribute(String dbValue) {
        return dbValue == null ? null : ValueEnum.fromValue(enumType, dbValue);
    }
}
