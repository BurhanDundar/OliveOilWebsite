package com.zeytinova.order;

import com.zeytinova.common.ValueEnum;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class OrderWebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, AdminOrderSort.class, value -> ValueEnum.fromValue(AdminOrderSort.class, value));
    }
}
