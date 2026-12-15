package com.zeytinova.support;

import com.zeytinova.storage.ImageStorage;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Testlerde bulut yerine bellekte çalışan depolama. */
public class InMemoryImageStorage implements ImageStorage {

    public static final String BASE_URL = "https://cdn.test";

    private final Map<String, byte[]> objects = new ConcurrentHashMap<>();
    private final Map<String, String> contentTypes = new ConcurrentHashMap<>();

    @Override
    public String store(String key, byte[] content, String contentType) {
        objects.put(key, content);
        contentTypes.put(key, contentType);
        return BASE_URL + "/" + key;
    }

    @Override
    public void delete(String key) {
        objects.remove(key);
        contentTypes.remove(key);
    }

    public boolean contains(String key) {
        return objects.containsKey(key);
    }

    public String contentTypeOf(String key) {
        return contentTypes.get(key);
    }

    public int size() {
        return objects.size();
    }
}
