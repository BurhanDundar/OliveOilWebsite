package com.zeytinova.storage;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
@EnableConfigurationProperties(StorageProperties.class)
class StorageConfig {

    @Bean
    @ConditionalOnMissingBean(ImageStorage.class)
    ImageStorage imageStorage(StorageProperties properties) {
        if (!properties.isConfigured()) {
            return new DisabledImageStorage();
        }
        if (!StringUtils.hasText(properties.accessKey()) || !StringUtils.hasText(properties.secretKey())
                || !StringUtils.hasText(properties.publicBaseUrl())) {
            throw new IllegalStateException(
                    "app.storage.bucket tanımlıysa access-key, secret-key ve public-base-url de zorunludur.");
        }
        return new S3ImageStorage(properties);
    }
}
