package com.zeytinova.product;

import com.zeytinova.common.error.ConflictException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;

/**
 * Stok miktarı bu sınıftan değiştirilmez: eşzamanlı siparişlerde doğru kalması için
 * yalnızca {@link StockService} üzerinden, veritabanında atomik olarak güncellenir.
 */
@Entity
@Table(name = "products")
public class Product {

    public static final int MAX_IMAGES = 8;

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private ProductCategory category;

    @Column(nullable = false)
    private Volume volume;

    @Column(nullable = false)
    private BigDecimal price;

    /** İndirim öncesi fiyat; doluysa ürün indirimdedir. */
    @Column(name = "compare_at_price")
    private BigDecimal compareAtPrice;

    @Column(name = "short_description", nullable = false)
    private String shortDescription;

    private String description;

    @Column(nullable = false)
    private boolean featured;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductStatus status;

    @Column(name = "stock_quantity", nullable = false, insertable = false, updatable = false)
    private int stockQuantity;

    @Column(name = "low_stock_threshold", nullable = false)
    private int lowStockThreshold;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @ElementCollection
    @CollectionTable(name = "product_highlights", joinColumns = @JoinColumn(name = "product_id"))
    @OrderColumn(name = "position")
    @Column(name = "text", nullable = false)
    @BatchSize(size = 50)
    private List<String> highlights = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    @BatchSize(size = 50)
    private List<ProductImage> images = new ArrayList<>();

    protected Product() {
        // JPA için
    }

    /** Yeni ürün taslak olarak başlar; görsel eklenip yayınlanana kadar mağazada görünmez. */
    static Product create(UUID id, String slug, ProductDetails details, Instant now) {
        Product product = new Product();
        product.id = id;
        product.slug = slug;
        product.status = ProductStatus.DRAFT;
        product.createdAt = now;
        product.apply(details, now);
        return product;
    }

    void update(ProductDetails details, Instant now) {
        apply(details, now);
    }

    private void apply(ProductDetails details, Instant now) {
        this.name = details.name();
        this.sku = details.sku();
        this.category = details.category();
        this.volume = details.volume();
        this.price = details.price();
        this.compareAtPrice = details.compareAtPrice();
        this.shortDescription = details.shortDescription();
        this.description = details.description();
        this.featured = details.featured();
        this.lowStockThreshold = details.lowStockThreshold();
        this.highlights.clear();
        this.highlights.addAll(details.highlights());
        this.updatedAt = now;
    }

    void changeStatus(ProductStatus newStatus, Instant now) {
        if (newStatus == ProductStatus.ACTIVE && images.isEmpty()) {
            throw new ConflictException("Ürünü yayınlamak için en az bir görsel eklenmelidir.");
        }
        this.status = newStatus;
        this.updatedAt = now;
    }

    /** Yükleme depoya yazılmadan önce çağrılır: sınır aşılmışsa boşuna dosya yüklenmez. */
    void ensureCanAddImage() {
        if (images.size() >= MAX_IMAGES) {
            throw new ConflictException("Bir ürüne en fazla %d görsel eklenebilir.".formatted(MAX_IMAGES));
        }
    }

    ProductImage addImage(String url, String storageKey, String altText, Instant now) {
        ensureCanAddImage();
        ProductImage image = new ProductImage(this, url, storageKey, altText, images.size());
        images.add(image);
        this.updatedAt = now;
        return image;
    }

    /** Silinen görseli döner (depodan silmesi için çağıran kullanır); kalanların sırası boşluksuz tutulur. */
    Optional<ProductImage> removeImage(UUID imageId, Instant now) {
        Optional<ProductImage> removed = images.stream().filter(image -> image.getId().equals(imageId)).findFirst();
        removed.ifPresent(image -> {
            images.remove(image);
            renumberImages();
            if (images.isEmpty() && status == ProductStatus.ACTIVE) {
                status = ProductStatus.DRAFT; // görselsiz ürün mağazada kalmaz
            }
            updatedAt = now;
        });
        return removed;
    }

    /** Verilen sıra, mevcut görsellerin tam bir permütasyonu olmalıdır. */
    boolean reorderImages(List<UUID> orderedIds, Instant now) {
        Set<UUID> current = new HashSet<>();
        images.forEach(image -> current.add(image.getId()));
        if (orderedIds.size() != current.size() || !current.equals(new HashSet<>(orderedIds))) {
            return false;
        }
        for (int position = 0; position < orderedIds.size(); position++) {
            UUID id = orderedIds.get(position);
            int target = position;
            images.stream().filter(image -> image.getId().equals(id)).findFirst().ifPresent(image -> image.moveTo(target));
        }
        images.sort((a, b) -> Integer.compare(a.getPosition(), b.getPosition()));
        this.updatedAt = now;
        return true;
    }

    boolean changeImageAltText(UUID imageId, String altText) {
        return images.stream().filter(image -> image.getId().equals(imageId)).findFirst()
                .map(image -> {
                    image.changeAltText(altText);
                    return true;
                }).orElse(false);
    }

    private void renumberImages() {
        for (int position = 0; position < images.size(); position++) {
            images.get(position).moveTo(position);
        }
    }

    public boolean isActive() {
        return status == ProductStatus.ACTIVE;
    }

    public boolean isInStock() {
        return stockQuantity > 0;
    }

    public StockState stockState() {
        if (stockQuantity <= 0) {
            return StockState.OUT_OF_STOCK;
        }
        return stockQuantity <= lowStockThreshold ? StockState.LOW_STOCK : StockState.IN_STOCK;
    }

    /** İndirim yüzdesi (tam sayıya yuvarlanmış); indirim yoksa 0. */
    public int discountPercent() {
        if (compareAtPrice == null) {
            return 0;
        }
        return compareAtPrice.subtract(price).multiply(BigDecimal.valueOf(100))
                .divide(compareAtPrice, 0, RoundingMode.HALF_UP).intValue();
    }

    public Optional<ProductImage> primaryImage() {
        return images.stream().findFirst();
    }

    public UUID getId() { return id; }
    public String getSlug() { return slug; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public ProductCategory getCategory() { return category; }
    public Volume getVolume() { return volume; }
    public BigDecimal getPrice() { return price; }
    public BigDecimal getCompareAtPrice() { return compareAtPrice; }
    public String getShortDescription() { return shortDescription; }
    public String getDescription() { return description; }
    public boolean isFeatured() { return featured; }
    public ProductStatus getStatus() { return status; }
    public int getStockQuantity() { return stockQuantity; }
    public int getLowStockThreshold() { return lowStockThreshold; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<String> getHighlights() { return List.copyOf(highlights); }
    public List<ProductImage> getImages() { return List.copyOf(images); }
}
