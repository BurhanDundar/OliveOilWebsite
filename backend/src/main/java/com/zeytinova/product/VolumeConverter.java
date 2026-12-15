package com.zeytinova.product;

import com.zeytinova.common.persistence.ValueEnumConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
class VolumeConverter extends ValueEnumConverter<Volume> {

    VolumeConverter() {
        super(Volume.class);
    }
}
