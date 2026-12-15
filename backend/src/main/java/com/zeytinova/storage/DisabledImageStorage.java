package com.zeytinova.storage;

/** Depolama yapılandırılmadığında kullanılır; uygulama açılır ama görsel yüklenemez. */
class DisabledImageStorage implements ImageStorage {

    private static final String MESSAGE = "Görsel depolama yapılandırılmamış (app.storage.bucket).";

    @Override
    public String store(String key, byte[] content, String contentType) {
        throw new StorageUnavailableException(MESSAGE);
    }

    @Override
    public void delete(String key) {
        throw new StorageUnavailableException(MESSAGE);
    }
}
