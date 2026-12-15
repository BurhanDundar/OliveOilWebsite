package com.zeytinova.product;

import com.zeytinova.product.dto.ProductResponse;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
class ProductController {

    private final ProductService productService;

    ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    List<ProductResponse> list(
            @RequestParam(required = false) List<ProductCategory> category,
            @RequestParam(required = false) List<Volume> volume,
            @RequestParam(name = "q", required = false) @Size(max = 100) String query,
            @RequestParam(required = false) ProductSort sort) {
        return productService.search(new ProductSearchCriteria(category, volume, query, sort));
    }

    @GetMapping("/{slug}")
    ProductResponse get(@PathVariable @Size(max = 120) String slug) {
        return productService.getBySlug(slug);
    }
}
