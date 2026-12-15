package com.zeytinova.product;

import com.zeytinova.product.dto.ProductResponse;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductResponse> search(ProductSearchCriteria criteria) {
        return productRepository
                .findAll(ProductSpecifications.from(criteria), criteria.sort().toSort())
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    public ProductResponse getBySlug(String slug) {
        return productRepository.findBySlugAndStatus(slug, ProductStatus.ACTIVE)
                .map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException(slug));
    }

    /** Sepete eklenebilir ürün: yayında olmayan ürün "bulunamadı" gibi davranır. */
    public Product requirePurchasable(UUID id) {
        return productRepository.findById(id).filter(Product::isActive)
                .orElseThrow(() -> new ProductNotFoundException(id.toString()));
    }

    /** Diğer feature'ların (sepet, sipariş) kullanımı için: ürün yoksa 404. */
    public Product requireById(UUID id) {
        return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id.toString()));
    }

    public List<Product> findAllByIds(Collection<UUID> ids) {
        return productRepository.findAllById(ids);
    }
}
