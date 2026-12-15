package com.zeytinova.product;

import com.zeytinova.common.ValueEnum;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Sorgu parametrelerindeki okunabilir değerleri (ör. "price-asc") enum'a çevirir. */
@Configuration
class ProductWebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, ProductCategory.class, value -> ValueEnum.fromValue(ProductCategory.class, value));
        registry.addConverter(String.class, Volume.class, value -> ValueEnum.fromValue(Volume.class, value));
        registry.addConverter(String.class, AdminProductSort.class, value -> ValueEnum.fromValue(AdminProductSort.class, value));
        registry.addConverter(String.class, ProductSort.class, value -> ValueEnum.fromValue(ProductSort.class, value));
    }
}
