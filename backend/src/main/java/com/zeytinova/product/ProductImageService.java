package com.zeytinova.product;

import com.zeytinova.audit.AuditAction;
import com.zeytinova.audit.AuditService;
import com.zeytinova.common.error.BadRequestException;
import com.zeytinova.common.error.ResourceNotFoundException;
import com.zeytinova.product.dto.ProductImageResponse;
import com.zeytinova.storage.ImageStorage;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Ürün görselleri: doğrulama, bulut depolamaya yazma ve veritabanı kaydı. */
@Service
@Transactional
public class ProductImageService {

    private static final int MAX_ALT_LENGTH = 255;

    private final AdminProductService adminProducts;
    private final ImageStorage storage;
    private final AuditService audit;
    private final Clock clock;

    ProductImageService(AdminProductService adminProducts, ImageStorage storage, AuditService audit, Clock clock) {
        this.adminProducts = adminProducts;
        this.storage = storage;
        this.audit = audit;
        this.clock = clock;
    }

    /** Multipart sınırıyla aynı değer; istek katmanı atlansa bile servis kendi başına korunur. */
    static final int MAX_IMAGE_BYTES = 5 * 1024 * 1024;

    public List<ProductImageResponse> add(UUID actorId, UUID productId, byte[] content, String altText) {
        if (content.length == 0) {
            throw new BadRequestException("Dosya boş.");
        }
        if (content.length > MAX_IMAGE_BYTES) {
            throw new ImageTooLargeException(MAX_IMAGE_BYTES / (1024 * 1024));
        }
        ImageSniffer.ImageType type = ImageSniffer.detect(content).orElseThrow(UnsupportedImageException::new);
        Product product = adminProducts.load(productId);
        product.ensureCanAddImage();

        String key = "products/%s/%s.%s".formatted(productId, UUID.randomUUID(), type.extension());
        String url = storage.store(key, content, type.contentType());
        deleteFromStorageUnlessCommitted(key); // veritabanı işlemi geri alınırsa yüklenen dosya yetim kalmasın

        ProductImage image = product.addImage(url, key, resolveAlt(altText, product), clock.instant());
        audit.record(actorId, AuditAction.PRODUCT_IMAGE_ADDED, AdminProductService.ENTITY_TYPE, productId.toString(),
                product.getName() + " (" + image.getId() + ")");
        return toResponses(product);
    }

    public List<ProductImageResponse> remove(UUID actorId, UUID productId, UUID imageId) {
        Product product = adminProducts.load(productId);
        ProductImage removed = product.removeImage(imageId, clock.instant()).orElseThrow(ImageNotFoundException::new);
        if (removed.getStorageKey() != null) {
            deleteFromStorageAfterCommit(removed.getStorageKey());
        }
        audit.record(actorId, AuditAction.PRODUCT_IMAGE_REMOVED, AdminProductService.ENTITY_TYPE, productId.toString(),
                product.getName() + " (" + imageId + ")");
        return toResponses(product);
    }

    public List<ProductImageResponse> reorder(UUID productId, List<UUID> orderedIds) {
        Product product = adminProducts.load(productId);
        if (!product.reorderImages(orderedIds, clock.instant())) {
            throw new BadRequestException("Sıralama, ürünün mevcut görsellerinin tamamını içermelidir.");
        }
        return toResponses(product);
    }

    public List<ProductImageResponse> changeAlt(UUID productId, UUID imageId, String altText) {
        Product product = adminProducts.load(productId);
        if (!product.changeImageAltText(imageId, altText.strip())) {
            throw new ImageNotFoundException();
        }
        return toResponses(product);
    }

    private String resolveAlt(String altText, Product product) {
        String alt = altText == null || altText.isBlank()
                ? "%s %s".formatted(product.getName(), product.getVolume().value())
                : altText.strip();
        return alt.length() > MAX_ALT_LENGTH ? alt.substring(0, MAX_ALT_LENGTH) : alt;
    }

    private List<ProductImageResponse> toResponses(Product product) {
        return product.getImages().stream().map(ProductImageResponse::from).toList();
    }

    private void deleteFromStorageAfterCommit(String key) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                storage.delete(key);
            }
        });
    }

    private void deleteFromStorageUnlessCommitted(String key) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    storage.delete(key);
                }
            }
        });
    }

    static class ImageNotFoundException extends ResourceNotFoundException {

        ImageNotFoundException() {
            super("Görsel bulunamadı.");
        }
    }
}
