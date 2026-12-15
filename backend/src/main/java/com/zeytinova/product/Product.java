package com.zeytinova.product;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "products")
public class Product {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private ProductCategory category;

    @Column(nullable = false)
    private Volume volume;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "image_path", nullable = false)
    private String imagePath;

    @Column(name = "image_alt", nullable = false)
    private String imageAlt;

    @Column(name = "short_description", nullable = false)
    private String shortDescription;

    @Column(nullable = false)
    private boolean featured;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @ElementCollection
    @CollectionTable(name = "product_highlights", joinColumns = @JoinColumn(name = "product_id"))
    @OrderColumn(name = "position")
    @Column(name = "text", nullable = false)
    @BatchSize(size = 50)
    private List<String> highlights;

    protected Product() {
        // JPA için
    }

    public UUID getId() { return id; }
    public String getSlug() { return slug; }
    public String getName() { return name; }
    public ProductCategory getCategory() { return category; }
    public Volume getVolume() { return volume; }
    public BigDecimal getPrice() { return price; }
    public String getImagePath() { return imagePath; }
    public String getImageAlt() { return imageAlt; }
    public String getShortDescription() { return shortDescription; }
    public boolean isFeatured() { return featured; }
    public Instant getCreatedAt() { return createdAt; }
    public List<String> getHighlights() { return highlights; }
}
