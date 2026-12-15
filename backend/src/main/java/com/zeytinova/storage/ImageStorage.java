package com.zeytinova.storage;

/** Görsel depolama soyutlaması: uygulama bulut sağlayıcısını bilmez (S3, R2, MinIO, test için bellek). */
public interface ImageStorage {

    /** Baytları verilen anahtarla saklar ve herkese açık adresini döner. */
    String store(String key, byte[] content, String contentType);

    /** Nesneyi siler; olmayan nesne hata değildir. */
    void delete(String key);
}
