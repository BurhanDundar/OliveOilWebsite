package com.zeytinova.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * `app.storage.*`. bucket boşsa görsel yükleme devre dışıdır (uygulama yine açılır).
 * AWS S3'te endpoint boş bırakılır; R2/MinIO için endpoint verilir.
 */
@ConfigurationProperties("app.storage")
public record StorageProperties(
        String bucket,
        @DefaultValue("us-east-1") String region,
        String endpoint,
        String accessKey,
        String secretKey,
        /** Görsellerin tarayıcıdan okunduğu taban adres (tercihen CDN), sonunda / olmadan. */
        String publicBaseUrl,
        @DefaultValue("false") boolean pathStyleAccess,
        /** Yalnızca yerel geliştirme: bucket yoksa oluşturur ve herkese okuma izni verir. */
        @DefaultValue("false") boolean createBucketIfMissing) {

    public boolean isConfigured() {
        return bucket != null && !bucket.isBlank();
    }
}
