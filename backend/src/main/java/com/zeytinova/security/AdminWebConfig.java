package com.zeytinova.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class AdminWebConfig implements WebMvcConfigurer {

    static final String ADMIN_PATH = "/api/v1/admin/**";

    private final AdminAccountVerifier verifier;

    AdminWebConfig(AdminAccountVerifier verifier) {
        this.verifier = verifier;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AdminAccessInterceptor(verifier)).addPathPatterns(ADMIN_PATH);
    }
}
