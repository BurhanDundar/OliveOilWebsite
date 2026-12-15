package com.zeytinova.product;

import com.zeytinova.common.api.PageResponse;
import com.zeytinova.common.api.Paging;
import com.zeytinova.common.error.BadRequestException;
import com.zeytinova.product.dto.AdminProductResponse;
import com.zeytinova.product.dto.ProductImageResponse;
import com.zeytinova.product.dto.ProductRequest;
import com.zeytinova.product.dto.ProductStatusRequest;
import com.zeytinova.product.dto.ReorderImagesRequest;
import com.zeytinova.product.dto.StockAdjustmentRequest;
import com.zeytinova.product.dto.StockMovementResponse;
import com.zeytinova.product.dto.UpdateImageRequest;
import com.zeytinova.security.CurrentUserId;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Yönetim ürün API'si. Ürünler silinmez, arşivlenir (geçmiş siparişler ürünlere bağlıdır). */
@RestController
@RequestMapping("/api/v1/admin/products")
class AdminProductController {

    private final AdminProductService productService;
    private final ProductImageService imageService;

    AdminProductController(AdminProductService productService, ProductImageService imageService) {
        this.productService = productService;
        this.imageService = imageService;
    }

    @GetMapping
    PageResponse<AdminProductResponse> list(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(required = false) ProductStatus status,
            @RequestParam(required = false) ProductCategory category,
            @RequestParam(required = false) StockFilter stock,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) AdminProductSort sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + Paging.DEFAULT_SIZE) int size) {
        return productService.search(query, status, category, stock, featured, sort, page, size);
    }

    @GetMapping("/{id}")
    AdminProductResponse get(@PathVariable UUID id) {
        return productService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    AdminProductResponse create(@CurrentUserId UUID actorId, @Valid @RequestBody ProductRequest request) {
        return productService.create(actorId, request);
    }

    @PutMapping("/{id}")
    AdminProductResponse update(@CurrentUserId UUID actorId, @PathVariable UUID id,
                                @Valid @RequestBody ProductRequest request) {
        return productService.update(actorId, id, request);
    }

    @PatchMapping("/{id}/status")
    AdminProductResponse changeStatus(@CurrentUserId UUID actorId, @PathVariable UUID id,
                                      @Valid @RequestBody ProductStatusRequest request) {
        return productService.changeStatus(actorId, id, request.status());
    }

    @PostMapping("/{id}/stock-adjustments")
    AdminProductResponse adjustStock(@CurrentUserId UUID actorId, @PathVariable UUID id,
                                     @Valid @RequestBody StockAdjustmentRequest request) {
        return productService.adjustStock(actorId, id, request.delta(), request.note());
    }

    @GetMapping("/{id}/stock-movements")
    PageResponse<StockMovementResponse> stockMovements(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + Paging.DEFAULT_SIZE) int size) {
        return productService.stockMovements(id, page, size);
    }

    @PostMapping(path = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    List<ProductImageResponse> uploadImage(@CurrentUserId UUID actorId, @PathVariable UUID id,
                                           @RequestParam("file") MultipartFile file,
                                           @RequestParam(name = "alt", required = false) String alt) {
        try {
            return imageService.add(actorId, id, file.getBytes(), alt);
        } catch (IOException e) {
            throw new BadRequestException("Dosya okunamadı.");
        }
    }

    @PutMapping("/{id}/images/order")
    List<ProductImageResponse> reorderImages(@PathVariable UUID id, @Valid @RequestBody ReorderImagesRequest request) {
        return imageService.reorder(id, request.imageIds());
    }

    @PatchMapping("/{id}/images/{imageId}")
    List<ProductImageResponse> updateImage(@PathVariable UUID id, @PathVariable UUID imageId,
                                           @Valid @RequestBody UpdateImageRequest request) {
        return imageService.changeAlt(id, imageId, request.alt());
    }

    @DeleteMapping("/{id}/images/{imageId}")
    List<ProductImageResponse> deleteImage(@CurrentUserId UUID actorId, @PathVariable UUID id,
                                           @PathVariable UUID imageId) {
        return imageService.remove(actorId, id, imageId);
    }
}
