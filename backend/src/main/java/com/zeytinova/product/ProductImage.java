package com.zeytinova.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "product_images")
public class ProductImage {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private String url;

    /** Bulut depolamadaki nesne anahtarı; statik (uygulamayla gelen) görsellerde null. */
    @Column(name = "storage_key")
    private String storageKey;

    @Column(name = "alt_text", nullable = false)
    private String altText;

    @Column(nullable = false)
    private int position;

    protected ProductImage() {
        // JPA için
    }

    ProductImage(Product product, String url, String storageKey, String altText, int position) {
        this.id = UUID.randomUUID();
        this.product = product;
        this.url = url;
        this.storageKey = storageKey;
        this.altText = altText;
        this.position = position;
    }

    void moveTo(int newPosition) {
        this.position = newPosition;
    }

    void changeAltText(String newAltText) {
        this.altText = newAltText;
    }

    public UUID getId() { return id; }
    public String getUrl() { return url; }
    public String getStorageKey() { return storageKey; }
    public String getAltText() { return altText; }
    public int getPosition() { return position; }
}
