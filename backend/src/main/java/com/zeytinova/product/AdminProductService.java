package com.zeytinova.product;

import com.zeytinova.audit.ActorDirectory;
import com.zeytinova.audit.AuditAction;
import com.zeytinova.audit.AuditService;
import com.zeytinova.common.Slugs;
import com.zeytinova.common.ValueEnum;
import com.zeytinova.common.api.PageResponse;
import com.zeytinova.common.api.Paging;
import com.zeytinova.common.error.BadRequestException;
import com.zeytinova.common.error.ConflictException;
import com.zeytinova.product.dto.AdminProductResponse;
import com.zeytinova.product.dto.ProductRequest;
import com.zeytinova.product.dto.StockMovementResponse;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AdminProductService {

    static final String ENTITY_TYPE = "PRODUCT";
    private static final int DEFAULT_LOW_STOCK_THRESHOLD = 5;
    private static final String SKU_PREFIX = "ZYT-";

    private final ProductRepository products;
    private final StockMovementRepository movements;
    private final StockService stockService;
    private final AuditService audit;
    private final ActorDirectory actors;
    private final Clock clock;

    AdminProductService(ProductRepository products, StockMovementRepository movements, StockService stockService,
                        AuditService audit, ActorDirectory actors, Clock clock) {
        this.products = products;
        this.movements = movements;
        this.stockService = stockService;
        this.audit = audit;
        this.actors = actors;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminProductResponse> search(String query, ProductStatus status, ProductCategory category,
                                                     StockFilter stock, Boolean featured, AdminProductSort sort,
                                                     int page, int size) {
        AdminProductSort effectiveSort = sort == null ? AdminProductSort.UPDATED_DESC : sort;
        return PageResponse.of(
                products.findAll(AdminProductSpecifications.matching(query, status, category, stock, featured),
                        Paging.of(page, size, effectiveSort.toSort())),
                AdminProductResponse::from);
    }

    @Transactional(readOnly = true)
    public AdminProductResponse get(UUID id) {
        return AdminProductResponse.from(load(id));
    }

    public AdminProductResponse create(UUID actorId, ProductRequest request) {
        ProductDetails details = toDetails(request, generateSkuIfMissing(request.sku()));
        String slug = request.slug() != null && !request.slug().isBlank()
                ? ensureSlugFree(request.slug())
                : uniqueSlugFor(details);

        UUID id = UUID.randomUUID();
        saveOrConflict(Product.create(id, slug, details, clock.instant()));
        if (request.initialStock() != null) {
            stockService.initialize(actorId, id, request.initialStock());
        }
        audit.record(actorId, AuditAction.PRODUCT_CREATED, ENTITY_TYPE, id.toString(), details.name() + " (" + details.sku() + ")");
        return get(id);
    }

    public AdminProductResponse update(UUID actorId, UUID id, ProductRequest request) {
        Product product = load(id);
        if (!Objects.equals(product.getSku(), request.sku()) && request.sku() != null
                && products.existsBySkuAndIdNot(request.sku(), id)) {
            throw new ConflictException("Bu SKU başka bir üründe kullanılıyor.");
        }
        String changes = describeChanges(product, request);
        product.update(toDetails(request, request.sku() != null ? request.sku() : product.getSku()), clock.instant());
        saveOrConflict(product);
        audit.record(actorId, AuditAction.PRODUCT_UPDATED, ENTITY_TYPE, id.toString(), changes);
        return get(id);
    }

    public AdminProductResponse changeStatus(UUID actorId, UUID id, ProductStatus newStatus) {
        Product product = load(id);
        ProductStatus oldStatus = product.getStatus();
        if (oldStatus != newStatus) {
            product.changeStatus(newStatus, clock.instant());
            audit.record(actorId, AuditAction.PRODUCT_STATUS_CHANGED, ENTITY_TYPE, id.toString(),
                    "%s → %s (%s)".formatted(oldStatus, newStatus, product.getName()));
        }
        return AdminProductResponse.from(product);
    }

    public AdminProductResponse adjustStock(UUID actorId, UUID id, int delta, String note) {
        Product product = load(id);
        String name = product.getName();
        String cleanNote = note == null || note.isBlank() ? null : note.strip();
        int stockAfter = stockService.adjust(actorId, id, delta, cleanNote);
        audit.record(actorId, AuditAction.PRODUCT_STOCK_ADJUSTED, ENTITY_TYPE, id.toString(),
                "%s: %+d → %d%s".formatted(name, delta, stockAfter, cleanNote == null ? "" : " (" + cleanNote + ")"));
        return get(id);
    }

    @Transactional(readOnly = true)
    public PageResponse<StockMovementResponse> stockMovements(UUID id, int page, int size) {
        load(id); // olmayan ürün 404
        return PageResponse.of(
                movements.findAllByProductId(id, Paging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))),
                movement -> StockMovementResponse.from(movement,
                        movement.getActorId() == null ? null : actors.emailOf(movement.getActorId())));
    }

    Product load(UUID id) {
        return products.findById(id).orElseThrow(() -> new ProductNotFoundException(id.toString()));
    }

    private ProductDetails toDetails(ProductRequest request, String sku) {
        return new ProductDetails(
                request.name().strip(),
                sku,
                parse(ProductCategory.class, request.category(), "kategori"),
                parse(Volume.class, request.volume(), "hacim"),
                request.price(),
                request.compareAtPrice(),
                request.shortDescription().strip(),
                request.description() == null || request.description().isBlank() ? null : request.description().strip(),
                request.highlights() == null ? List.of() : request.highlights().stream().map(String::strip).toList(),
                Boolean.TRUE.equals(request.featured()),
                request.lowStockThreshold() == null ? DEFAULT_LOW_STOCK_THRESHOLD : request.lowStockThreshold());
    }

    private static <E extends Enum<E> & ValueEnum> E parse(Class<E> type, String value, String label) {
        try {
            return ValueEnum.fromValue(type, value.strip());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Geçersiz " + label + ": " + value);
        }
    }

    private String generateSkuIfMissing(String sku) {
        if (sku != null && !sku.isBlank()) {
            if (products.existsBySku(sku)) {
                throw new ConflictException("Bu SKU başka bir üründe kullanılıyor.");
            }
            return sku;
        }
        String generated;
        do {
            generated = SKU_PREFIX + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        } while (products.existsBySku(generated));
        return generated;
    }

    private String ensureSlugFree(String slug) {
        if (products.existsBySlug(slug)) {
            throw new ConflictException("Bu slug başka bir üründe kullanılıyor.");
        }
        return slug;
    }

    /** "Ad + hacim"den slug üretir; çakışırsa -2, -3 ... eklenir. */
    private String uniqueSlugFor(ProductDetails details) {
        String base = Slugs.from(details.name() + " " + details.volume().value().replace(" ", ""));
        String candidate = base;
        for (int suffix = 2; products.existsBySlug(candidate); suffix++) {
            candidate = base + "-" + suffix;
        }
        return candidate;
    }

    /** Eşzamanlı çakışmalarda (aynı slug/SKU) veritabanı kısıtı devreye girer; kullanıcıya anlamlı hata döner. */
    private void saveOrConflict(Product product) {
        try {
            products.saveAndFlush(product);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Slug ya da SKU başka bir üründe kullanılıyor.");
        }
    }

    private String describeChanges(Product product, ProductRequest request) {
        StringBuilder changes = new StringBuilder(product.getName());
        if (product.getPrice().compareTo(request.price()) != 0) {
            changes.append(" | fiyat ").append(product.getPrice()).append(" → ").append(request.price());
        }
        if (!Objects.equals(product.getCompareAtPrice() == null ? null : product.getCompareAtPrice().stripTrailingZeros(),
                request.compareAtPrice() == null ? null : request.compareAtPrice().stripTrailingZeros())) {
            changes.append(" | eski fiyat ").append(product.getCompareAtPrice()).append(" → ").append(request.compareAtPrice());
        }
        return changes.toString();
    }
}
